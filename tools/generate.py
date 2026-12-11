"""data/companions.json から、お供の Java 定数・翻訳・アイテムモデル・仮テクスチャを作る。

使い方:
    python3 tools/generate.py          # 生成する
    python3 tools/generate.py --check  # 生成済みのファイルが最新かだけ確かめる（CI 用）

生成したファイル（src/main/generated/ 以下）は手で直さない。
テクスチャは art/textures/ に同じ名前の手描きファイルがあれば、そちらを優先してコピーする。
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import png  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "data" / "companions.json"
OUT = ROOT / "src" / "main" / "generated"
ART = ROOT / "art" / "textures"
MOD_ID = "otomo"
PACKAGE = "io.github.ikeidodomaru.otomo.generated"


def hex_rgb(text):
    text = text.lstrip("#")
    return tuple(int(text[i:i + 2], 16) for i in (0, 2, 4))


def shade(rgb, factor):
    return tuple(max(0, min(255, round(c * factor))) for c in rgb)


def java_float(value):
    return f"{float(value)}F"


# ---------------------------------------------------------------- Java

def gen_java(data):
    follow = data["follow"]
    lines = [
        f"package {PACKAGE};",
        "",
        "import java.util.List;",
        "",
        "/** tools/generate.py が data/companions.json から生成する。手で編集しない。 */",
        "public final class GeneratedCompanions {",
        "\tprivate GeneratedCompanions() {",
        "\t}",
        "",
        "\tpublic record Spec(String id, float width, float height, float modelScale, double speed) {",
        "\t}",
        "",
        f"\tpublic static final double START_DISTANCE = {float(follow['start_distance'])};",
        f"\tpublic static final double STOP_DISTANCE = {float(follow['stop_distance'])};",
        f"\tpublic static final double TELEPORT_DISTANCE = {float(follow['teleport_distance'])};",
        f"\tpublic static final boolean FOLLOW_ACROSS_DIMENSIONS = {str(bool(follow['follow_across_dimensions'])).lower()};",
        "",
        "\tpublic static final List<Spec> ALL = List.of(",
    ]
    specs = []
    for c in data["companions"]:
        specs.append(
            f"\t\tnew Spec(\"{c['id']}\", {java_float(c['width'])}, {java_float(c['height'])}, "
            f"{java_float(c['model_scale'])}, {float(c['speed'])})"
        )
    lines.append(",\n".join(specs))
    lines += ["\t);", "}", ""]
    path = OUT / "java" / Path(*PACKAGE.split(".")) / "GeneratedCompanions.java"
    return {path: "\n".join(lines).encode()}


# ---------------------------------------------------------------- 翻訳・モデル

def dump(obj):
    return (json.dumps(obj, ensure_ascii=False, indent=2) + "\n").encode()


def gen_assets(data):
    assets = OUT / "resources" / "assets" / MOD_ID
    files = {}
    ja, en = {}, {}
    for c in data["companions"]:
        cid = c["id"]
        item = f"{cid}_bell"
        ja[f"entity.{MOD_ID}.{cid}"] = c["name_ja"]
        en[f"entity.{MOD_ID}.{cid}"] = c["name_en"]
        ja[f"item.{MOD_ID}.{item}"] = c["item_name_ja"]
        en[f"item.{MOD_ID}.{item}"] = c["item_name_en"]
        files[assets / "items" / f"{item}.json"] = dump(
            {"model": {"type": "minecraft:model", "model": f"{MOD_ID}:item/{item}"}})
        files[assets / "models" / "item" / f"{item}.json"] = dump(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD_ID}:item/{item}"}})
    ja[f"itemGroup.{MOD_ID}.companions"] = "お供"
    en[f"itemGroup.{MOD_ID}.companions"] = "Companions"
    ja[f"message.{MOD_ID}.summoned"] = "%s がやってきた"
    en[f"message.{MOD_ID}.summoned"] = "%s has arrived"
    files[assets / "lang" / "ja_jp.json"] = dump(dict(sorted(ja.items())))
    files[assets / "lang" / "en_us.json"] = dump(dict(sorted(en.items())))
    return files


# ---------------------------------------------------------------- 仮テクスチャ

def blank(w, h):
    return [[(0, 0, 0, 0) for _ in range(w)] for _ in range(h)]


def fill(img, u0, v0, u1, v1, rgb):
    for v in range(v0, v1):
        for u in range(u0, u1):
            img[v][u] = (*rgb, 255)


def box_faces(img, u, v, w, h, d, side, top, bottom=None, front=None):
    """Minecraft の箱の展開図（texOffs(u, v), 大きさ w×h×d）を塗る。"""
    bottom = bottom or side
    front = front or side
    fill(img, u + d, v, u + d + w, v + d, top)                      # 上
    fill(img, u + d + w, v, u + d + 2 * w, v + d, bottom)           # 下
    fill(img, u, v + d, u + d, v + d + h, side)                     # 右
    fill(img, u + d, v + d, u + d + w, v + d + h, front)            # 前
    fill(img, u + d + w, v + d, u + 2 * d + w, v + d + h, side)     # 左
    fill(img, u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h, side)  # 後ろ


def entity_texture(c):
    """CompanionModel の展開図に合わせた 64×64 の仮テクスチャ。"""
    body = hex_rgb(c["body_color"])
    accent = hex_rgb(c["accent_color"])
    top = shade(body, 1.1)
    dark = shade(body, 0.8)
    eye = (34, 28, 30)
    img = blank(64, 64)
    box_faces(img, 0, 0, 6, 6, 5, body, top, front=body)          # 頭
    img[5 + 3][5 + 1] = (*eye, 255)                               # 目（前の面の中）
    img[5 + 3][5 + 4] = (*eye, 255)
    box_faces(img, 22, 0, 3, 2, 2, accent, accent)                # 鼻先
    img[2][22 + 2 + 1] = (*eye, 255)                              # 鼻
    box_faces(img, 0, 12, 2, 2, 1, dark, dark)                    # 耳
    box_faces(img, 0, 16, 6, 5, 9, body, top, bottom=accent)      # 胴
    box_faces(img, 32, 16, 2, 4, 2, dark, dark, bottom=shade(body, 0.6))  # 足
    box_faces(img, 32, 24, 2, 2, 5, body, top)                    # しっぽ
    fill(img, 32 + 2 * 5 + 2, 24 + 5, 32 + 2 * 5 + 4, 24 + 7, accent)  # しっぽの先（後ろの面）
    return png.encode_rgba(64, 64, img)


BELL = [
    "................",
    "................",
    ".......oo.......",
    "......o..o......",
    "......oooo......",
    ".....oBBBBo.....",
    "....oBHBBBBo....",
    "....oBHBBBBo....",
    "....oBBBBBBo....",
    "...oBBBBBBBBo...",
    "...oBBBBBBBBo...",
    "..oDDDDDDDDDDo..",
    "..oooooAAooooo..",
    ".......AA.......",
    "................",
    "................",
]


def item_texture(c):
    body = hex_rgb(c["body_color"])
    accent = hex_rgb(c["accent_color"])
    palette = {
        "o": shade(body, 0.45),
        "B": body,
        "H": shade(accent, 1.0),
        "D": shade(body, 0.75),
        "A": accent,
    }
    img = blank(16, 16)
    for y, row in enumerate(BELL):
        for x, ch in enumerate(row):
            if ch in palette:
                img[y][x] = (*palette[ch], 255)
    return png.encode_rgba(16, 16, img)


def texture(kind, name, make):
    hand = ART / kind / f"{name}.png"
    return hand.read_bytes() if hand.exists() else make()


def gen_textures(data):
    tex = OUT / "resources" / "assets" / MOD_ID / "textures"
    files = {}
    for c in data["companions"]:
        cid = c["id"]
        files[tex / "entity" / f"{cid}.png"] = texture("entity", cid, lambda c=c: entity_texture(c))
        files[tex / "item" / f"{cid}_bell.png"] = texture("item", f"{cid}_bell", lambda c=c: item_texture(c))
    return files


# ---------------------------------------------------------------- 本体

def validate(data):
    ids = [c["id"] for c in data["companions"]]
    if len(ids) != len(set(ids)):
        sys.exit("companions.json: id が重複している")
    for c in data["companions"]:
        if not c["id"].replace("_", "").isalnum() or c["id"] != c["id"].lower():
            sys.exit(f"companions.json: id は英小文字・数字・_ だけにする: {c['id']}")


def main():
    data = json.loads(DATA.read_text(encoding="utf-8"))
    validate(data)
    files = {}
    files.update(gen_java(data))
    files.update(gen_assets(data))
    files.update(gen_textures(data))

    existing = {p for p in OUT.rglob("*") if p.is_file()} if OUT.exists() else set()
    stale = sorted(existing - set(files))
    changed = sorted(p for p, b in files.items() if not p.exists() or p.read_bytes() != b)

    if "--check" in sys.argv:
        if stale or changed:
            for p in stale + changed:
                print("古い:", p.relative_to(ROOT))
            sys.exit("生成ファイルが data/companions.json と合っていない。python3 tools/generate.py を実行する。")
        print("生成ファイルは最新")
        return

    for p in stale:
        p.unlink()
    for p in changed:
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_bytes(files[p])
    print(f"{len(files)} ファイル（変更 {len(changed)}・削除 {len(stale)}）")


if __name__ == "__main__":
    main()
