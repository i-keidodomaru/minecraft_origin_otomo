"""お供の形（箱の組み合わせ）と塗り方。

ここが見た目の元データ。generate.py がこれを読んで
- Java の GeneratedModels（ゲーム内のモデル）
- 64×64 のテクスチャ
- 確認用のプレビュー画像（tools/preview.py）
を作る。座標は Minecraft のモデルと同じ（1 = 1/16 ブロック、y は下向き、地面は y=24、顔は -z 向き）。

part:
    name    部品の名前。head / body / right_arm / left_arm / right_leg / left_leg / tail /
            right_wing / left_wing / right_ear / left_ear / right_antenna / left_antenna は動きが付く
    parent  親の部品（None なら根元）。子は親と一緒に動く
    pivot   回転の中心（親からの相対位置）
    cubes   箱のリスト
cube:
    uv      テクスチャ上の位置（展開図の左上）
    box     (x, y, z, 幅, 高さ, 奥行き)（pivot からの相対位置）
    mirror  テクスチャを左右反転するか
    paint   塗り方（下の paint_cube を参照）。色は文字で書き、companions.json の palette で色に変える
"""


def cube(uv, box, paint, mirror=False):
    return {"uv": uv, "box": box, "paint": paint, "mirror": mirror}


def part(name, pivot, cubes, parent=None):
    return {"name": name, "parent": parent, "pivot": pivot, "cubes": cubes}


# ---------------------------------------------------------------- ジバシャン（赤い猫・二本足）
# R 赤 / C クリーム / P ピンク / K 目と口 / W 目の光 / L しっぽの先の水色

CAT_FACE = [
    "RRRRRRRRRR",
    "RRRRRRRRRR",
    "RRWKRRWKRR",
    "RRKKRRKKRR",
    "RCCCPPCCCR",
    "RCCKCCKCCR",
    "RCCCKKCCCR",
    "RCCCCCCCCR",
]

# ずんぐりむっくり：大きな頭、まるい胴、太くて短い足。
CAT = [
    part("head", (0, 14, 0), [
        cube((0, 0), (-5, -8, -4, 10, 8, 8), {"all": "R", "bottom": "C", "front": CAT_FACE}),
    ]),
    part("right_ear", (-3, -8, -0.5), [
        cube((36, 0), (-1.5, -3, -0.5, 3, 3, 1), {"all": "R", "front": ["RRR", "RPR", "PPP"]}),
    ], parent="head"),
    part("left_ear", (3, -8, -0.5), [
        cube((36, 0), (-1.5, -3, -0.5, 3, 3, 1), {"all": "R", "front": ["RRR", "RPR", "PPP"]}, mirror=True),
    ], parent="head"),
    part("body", (0, 14, 0), [
        cube((0, 16), (-4.5, 0, -3, 9, 6, 6), {"all": "R", "front": [
            "RRCCCCCRR",
            "RCCCCCCCR",
            "RCCCCCCCR",
            "RCCCCCCCR",
            "RRCCCCCRR",
            "RRRRRRRRR",
        ]}),
    ]),
    part("right_arm", (-5.5, 14.5, 0), [
        cube((12, 28), (-1, 0, -1, 2, 4, 2), {"all": "R", "rows": "RRRC", "bottom": "C"}),
    ]),
    part("left_arm", (5.5, 14.5, 0), [
        cube((12, 28), (-1, 0, -1, 2, 4, 2), {"all": "R", "rows": "RRRC", "bottom": "C"}, mirror=True),
    ]),
    part("right_leg", (-2, 20, 0), [
        cube((0, 28), (-1.5, 0, -1.5, 3, 4, 3), {"all": "R", "rows": "RRRC", "bottom": "C"}),
    ]),
    part("left_leg", (2, 20, 0), [
        cube((0, 28), (-1.5, 0, -1.5, 3, 4, 3), {"all": "R", "rows": "RRRC", "bottom": "C"}, mirror=True),
    ]),
    # しっぽは1本。後ろへ出て、上に曲がる。先は水色。
    part("tail", (0, 18, 3), [
        cube((44, 0), (-1, -1, 0, 2, 2, 3), {"all": "R"}),
        cube((44, 6), (-1, -6, 3, 2, 5, 2), {"all": "R", "top": "L", "rows": "LLRRR"}),
    ]),
]

# ---------------------------------------------------------------- はっち君（黄色い蜂）
# Y 黄 / B しま模様の茶 / K 目と口 / W 目の光 / P ほっぺ / O 触角の玉 / L 羽
# T タキシードの黒 / S シャツの白 / N 蝶ネクタイの紺

BEE_FACE = [
    "YYYYYYYYYY",
    "YYYYYYYYYY",
    "YYWKYYWKYY",
    "YYKKYYKKYY",
    "YPPYYYYPPY",
    "YYYKYYKYYY",
    "YYYYKKYYYY",
    "YYYYYYYYYY",
]

# ずんぐりむっくり：大きな頭、まるい胴、太くて短い足。
BEE = [
    part("head", (0, 14, 0), [
        cube((0, 0), (-5, -8, -4, 10, 8, 8), {"all": "Y", "front": BEE_FACE}),
    ]),
    part("right_antenna", (-2.5, -8, 0), [
        cube((36, 0), (-0.5, -2, -0.5, 1, 2, 1), {"all": "K"}),
        cube((40, 0), (-1, -4, -1, 2, 2, 2), {"all": "O"}),
    ], parent="head"),
    part("left_antenna", (2.5, -8, 0), [
        cube((36, 0), (-0.5, -2, -0.5, 1, 2, 1), {"all": "K"}, mirror=True),
        cube((40, 0), (-1, -4, -1, 2, 2, 2), {"all": "O"}, mirror=True),
    ], parent="head"),
    part("body", (0, 14, 0), [
        # タキシード（上の5段）。すそから下は、しま模様の胴が見える。
        cube((0, 16), (-4.5, 0, -3, 9, 7, 6), {"all": "T", "rows": "TTTTTBY", "bottom": "Y", "front": [
            "TTSNNNSTT",
            "TTTSSSTTT",
            "TTTSSSTTT",
            "TTTTSTTTT",
            "TTTTTTTTT",
            "BBBBBBBBB",
            "YYYYYYYYY",
        ]}),
    ]),
    part("right_wing", (-1.5, 1.5, 3), [
        cube((36, 8), (-4, -2, 0, 4, 4, 1), {"all": "L"}),
    ], parent="body"),
    part("left_wing", (1.5, 1.5, 3), [
        cube((36, 8), (0, -2, 0, 4, 4, 1), {"all": "L"}, mirror=True),
    ], parent="body"),
    part("tail", (0, 5.5, 3), [
        cube((48, 0), (-0.5, -0.5, 0, 1, 1, 1), {"all": "B"}),
    ], parent="body"),
    part("right_arm", (-5.5, 15, 0), [
        cube((12, 29), (-1, 0, -1, 2, 3, 2), {"all": "T", "rows": "TTY", "bottom": "Y"}),
    ]),
    part("left_arm", (5.5, 15, 0), [
        cube((12, 29), (-1, 0, -1, 2, 3, 2), {"all": "T", "rows": "TTY", "bottom": "Y"}, mirror=True),
    ]),
    part("right_leg", (-2, 21, 0), [
        cube((0, 29), (-1.5, 0, -1.5, 3, 3, 3), {"all": "Y", "rows": "YYB", "bottom": "B"}),
    ]),
    part("left_leg", (2, 21, 0), [
        cube((0, 29), (-1.5, 0, -1.5, 3, 3, 3), {"all": "Y", "rows": "YYB", "bottom": "B"}, mirror=True),
    ]),
]

MODELS = {"cat": CAT, "bee": BEE}

SIDES = ("front", "back", "right", "left")
FACES = ("top", "bottom") + SIDES


def face_rects(uv, w, h, d):
    """箱の展開図での各面の位置 (u0, v0, 幅, 高さ)。"""
    u, v = uv
    return {
        "top": (u + d, v, w, d),
        "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h),
        "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h),
        "back": (u + 2 * d + w, v + d, w, h),
    }


def paint_face(spec, face, fw, fh):
    """面の色を文字の2次元リストで返す。
    優先順：面ごとの指定（文字1つ＝塗りつぶし、リスト＝絵）> rows（側面の行ごとの色）> all。"""
    if face in spec:
        value = spec[face]
        if isinstance(value, str):
            return [[value] * fw for _ in range(fh)]
        if len(value) != fh or any(len(r) != fw for r in value):
            raise ValueError(f"{face} の絵の大きさが {fw}×{fh} と合わない")
        return [list(r) for r in value]
    if face in SIDES and "rows" in spec:
        rows = spec["rows"]
        if len(rows) != fh:
            raise ValueError(f"rows の行数が高さ {fh} と合わない")
        return [[c] * fw for c in rows]
    return [[spec["all"]] * fw for _ in range(fh)]


def cube_faces(c):
    """(面の名前, 展開図の位置, 色の2次元リスト) を返す。"""
    x, y, z, w, h, d = c["box"]
    w, h, d = int(w), int(h), int(d)
    for face, (u0, v0, fw, fh) in face_rects(c["uv"], w, h, d).items():
        yield face, (u0, v0, fw, fh), paint_face(c["paint"], face, fw, fh)


def absolute_cubes(model):
    """部品の親子をたどって、箱を絶対座標にしたもの（プレビュー用）。"""
    origin = {}
    for p in model:
        px, py, pz = p["pivot"]
        if p["parent"]:
            ox, oy, oz = origin[p["parent"]]
            px, py, pz = px + ox, py + oy, pz + oz
        origin[p["name"]] = (px, py, pz)
        for c in p["cubes"]:
            x, y, z, w, h, d = c["box"]
            yield (px + x, py + y, pz + z, w, h, d), c
