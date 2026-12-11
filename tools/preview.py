"""お供の見た目を、正面・横・後ろから見たプレビュー画像にする（デザイン確認用）。

使い方:
    python3 tools/preview.py      # docs/preview/<id>.png を作る

ゲームと同じ形（tools/models.py）と色（data/companions.json）から描く。
動き（歩く・羽ばたく）は付かない、止まった姿勢の絵。
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import models  # noqa: E402
import png  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "data" / "companions.json"
OUT = ROOT / "docs" / "preview"
SCALE = 12  # 1ピクセル（1/16ブロック）を何ピクセルで描くか
CANVAS = 32  # 1つの向きの絵の大きさ（モデルの単位）
BACKGROUND = (236, 238, 242, 255)


def hex_rgb(text):
    text = text.lstrip("#")
    return tuple(int(text[i:i + 2], 16) for i in (0, 2, 4))


def shade(rgb, factor):
    return tuple(max(0, min(255, round(c * factor))) for c in rgb)


# 向きごとに：見える面、画面の横の座標の決め方、手前ほど小さくなる奥行きの値
VIEWS = {
    # 正面から見ると、お供の右手（-x）は画面の左に来る
    "front": ("front", lambda x, z, w, d: (x, w), lambda x, z, w, d: z),
    # 右側から見ると、顔（-z）は画面の右に来る
    "side": ("right", lambda x, z, w, d: (-(z + d), d), lambda x, z, w, d: x),
    "back": ("back", lambda x, z, w, d: (-(x + w), w), lambda x, z, w, d: -(z + d)),
}


def render_view(model, palette, view):
    face, horizontal, depth = VIEWS[view]
    size = CANVAS * SCALE
    img = [[BACKGROUND for _ in range(size)] for _ in range(size)]
    faces = []
    for (x, y, z, w, h, d), c in models.absolute_cubes(model):
        colors = dict((f, col) for f, _r, col in models.cube_faces(c))[face]
        left, width = horizontal(x, z, w, d)
        faces.append((depth(x, z, w, d), left, y, width, h, colors))
    # 奥から順に描く（手前の面が上に重なる）
    for _depth, left, top, width, height, colors in sorted(faces, key=lambda f: -f[0]):
        cols, rows = len(colors[0]), len(colors)
        x0 = (left + CANVAS / 2) * SCALE
        y0 = (top - (24 - CANVAS + 2)) * SCALE
        pw, ph = width * SCALE / cols, height * SCALE / rows
        tint = 0.92 if face in ("right", "back") else 1.0
        for r in range(rows):
            for k in range(cols):
                rgb = shade(palette[colors[r][k]], tint)
                for py in range(int(y0 + r * ph), int(y0 + (r + 1) * ph)):
                    for px in range(int(x0 + k * pw), int(x0 + (k + 1) * pw)):
                        if 0 <= px < size and 0 <= py < size:
                            img[py][px] = (*rgb, 255)
    return img


def main():
    data = json.loads(DATA.read_text(encoding="utf-8"))
    OUT.mkdir(parents=True, exist_ok=True)
    for c in data["companions"]:
        palette = {k: hex_rgb(v) for k, v in c["palette"].items()}
        model = models.MODELS[c["model"]]
        views = [render_view(model, palette, v) for v in ("front", "side", "back")]
        rows = [sum((v[y] for v in views), []) for y in range(len(views[0]))]
        path = OUT / f"{c['id']}.png"
        png.write_rgba(path, len(rows[0]), len(rows), rows)
        print(path.relative_to(ROOT))


if __name__ == "__main__":
    main()
