"""data/companions.json と tools/models.py から、お供の Java 定数・モデル・翻訳・アイテムモデル・テクスチャを作る。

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
import models  # noqa: E402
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
        "\tpublic record Spec(String id, String model, float width, float height, float modelScale, double speed) {",
        "\t}",
        "",
        f"\tpublic static final double START_DISTANCE = {float(follow['start_distance'])};",
        f"\tpublic static final double STOP_DISTANCE = {float(follow['stop_distance'])};",
        f"\tpublic static final double TELEPORT_DISTANCE = {float(follow['teleport_distance'])};",
        f"\tpublic static final boolean FOLLOW_ACROSS_DIMENSIONS = {str(bool(follow['follow_across_dimensions'])).lower()};",
        f"\tpublic static final boolean WELCOME_ON_FIRST_JOIN = {str(bool(data['welcome_on_first_join'])).lower()};",
        f"\tpublic static final boolean SUMMON_ITEMS = {str(bool(data['summon_items'])).lower()};",
        "",
        "\tpublic static final List<Spec> ALL = List.of(",
    ]
    specs = []
    for c in data["companions"]:
        specs.append(
            f"\t\tnew Spec(\"{c['id']}\", \"{c['model']}\", {java_float(c['width'])}, {java_float(c['height'])}, "
            f"{java_float(c['model_scale'])}, {float(c['speed'])})"
        )
    lines.append(",\n".join(specs))
    lines += ["\t);", "}", ""]
    path = OUT / "java" / Path(*PACKAGE.split(".")) / "GeneratedCompanions.java"
    return {path: "\n".join(lines).encode()}


def gen_models_java():
    """tools/models.py の形を、クライアントがモデルを組み立てるためのデータにする。"""
    lines = [
        f"package {PACKAGE};",
        "",
        "import java.util.List;",
        "import java.util.Map;",
        "",
        "/** tools/generate.py が tools/models.py から生成する。手で編集しない。 */",
        "public final class GeneratedModels {",
        "\tprivate GeneratedModels() {",
        "\t}",
        "",
        "\tpublic record Cube(int u, int v, float x, float y, float z, float width, float height, float depth, boolean mirror) {",
        "\t}",
        "",
        "\t/** parent が null なら根元の部品。親は必ず子より前に並ぶ。 */",
        "\tpublic record Part(String name, String parent, float pivotX, float pivotY, float pivotZ, List<Cube> cubes) {",
        "\t}",
        "",
        "\tpublic static final Map<String, List<Part>> MODELS = Map.of(",
    ]
    entries = []
    for name, model in models.MODELS.items():
        parts = []
        for p in model:
            cubes = ",\n".join(
                "\t\t\t\t\tnew Cube({u}, {v}, {box}, {mirror})".format(
                    u=c["uv"][0], v=c["uv"][1],
                    box=", ".join(java_float(n) for n in c["box"]),
                    mirror=str(c["mirror"]).lower())
                for c in p["cubes"])
            parent = f'"{p["parent"]}"' if p["parent"] else "null"
            pivot = ", ".join(java_float(n) for n in p["pivot"])
            parts.append(f'\t\t\tnew Part("{p["name"]}", {parent}, {pivot}, List.of(\n{cubes}))')
        entries.append(f'\t\t"{name}", List.of(\n' + ",\n".join(parts) + ")")
    lines.append(",\n".join(entries))
    lines += ["\t);", "}", ""]
    path = OUT / "java" / Path(*PACKAGE.split(".")) / "GeneratedModels.java"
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
        if not data["summon_items"]:
            continue
        ja[f"item.{MOD_ID}.{item}"] = c["item_name_ja"]
        en[f"item.{MOD_ID}.{item}"] = c["item_name_en"]
        files[assets / "items" / f"{item}.json"] = dump(
            {"model": {"type": "minecraft:model", "model": f"{MOD_ID}:item/{item}"}})
        files[assets / "models" / "item" / f"{item}.json"] = dump(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD_ID}:item/{item}"}})
    if data["summon_items"]:
        ja[f"itemGroup.{MOD_ID}.companions"] = "お供"
        en[f"itemGroup.{MOD_ID}.companions"] = "Companions"
    ja[f"message.{MOD_ID}.summoned"] = "%s がやってきた"
    en[f"message.{MOD_ID}.summoned"] = "%s has arrived"
    ja[f"message.{MOD_ID}.welcome"] = "%s がお供になった！"
    en[f"message.{MOD_ID}.welcome"] = "%s joined you as a companion!"
    files[assets / "lang" / "ja_jp.json"] = dump(dict(sorted(ja.items())))
    files[assets / "lang" / "en_us.json"] = dump(dict(sorted(en.items())))
    return files


# ---------------------------------------------------------------- 仮テクスチャ

def blank(w, h):
    return [[(0, 0, 0, 0) for _ in range(w)] for _ in range(h)]


def entity_texture(c):
    """tools/models.py の塗り方と companions.json の palette から 64×64 のテクスチャを作る。"""
    palette = {k: hex_rgb(v) for k, v in c["palette"].items()}
    img = blank(64, 64)
    for p in models.MODELS[c["model"]]:
        for cube in p["cubes"]:
            for _face, (u0, v0, fw, fh), colors in models.cube_faces(cube):
                for dy, row in enumerate(colors):
                    for dx, key in enumerate(row):
                        img[v0 + dy][u0 + dx] = (*palette[key], 255)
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
    body = hex_rgb(c["palette"][c["icon"]["body"]])
    accent = hex_rgb(c["palette"][c["icon"]["accent"]])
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
        if data["summon_items"]:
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
        if c["model"] not in models.MODELS:
            sys.exit(f"companions.json: model {c['model']} は tools/models.py に無い")
        used = {k for p in models.MODELS[c["model"]] for cube in p["cubes"]
                for _f, _r, colors in models.cube_faces(cube) for row in colors for k in row}
        owner = {}
        for p in models.MODELS[c["model"]]:
            for cube in p["cubes"]:
                for _f, (u0, v0, fw, fh), _c in models.cube_faces(cube):
                    for v in range(v0, v0 + fh):
                        for u in range(u0, u0 + fw):
                            if not (0 <= u < 64 and 0 <= v < 64):
                                sys.exit(f"tools/models.py: {c['model']} の {p['name']} がテクスチャ（64×64）からはみ出している")
                            prev = owner.setdefault((u, v), (p["name"], cube["uv"]))
                            if prev[1] != cube["uv"]:
                                sys.exit(f"tools/models.py: {c['model']} の {p['name']} と {prev[0]} のテクスチャが重なっている")
        missing = used - set(c["palette"])
        if missing:
            sys.exit(f"companions.json: {c['id']} の palette に {sorted(missing)} が無い")


def main():
    data = json.loads(DATA.read_text(encoding="utf-8"))
    validate(data)
    files = {}
    files.update(gen_java(data))
    files.update(gen_models_java())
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
