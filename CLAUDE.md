# otomo

プレイヤーについて歩く「お供」MOBを追加する Minecraft MOD。オーナーは日本語話者なので、会話・コミットメッセージ・ドキュメントは日本語で書く。

## 必ず読むもの

- `docs/COMPANIONS.md`：仕様・進み具合・決まっていないこと
- `data/companions.json`：お供のデータ（すべてのお供コンテンツの元データ）

## 決まっていること

- Fabric、Minecraft Java版 26.4、Java 25。Fabric のバージョンは推測せず、meta.fabricmc.net / fabricmc.net/develop で確かめてから上げる。
- ガーデニングMOD（minecraft_garden）とは別の、単独のMOD。MOD ID は `otomo`。
- データ駆動：お供の数値・名前を変えるときは `data/companions.json` を編集し、`python3 tools/generate.py` で `src/main/generated/` を作り直す。生成されたファイルを手で直さない。
- 翻訳は `ja_jp` と `en_us` の両方を出す。
- テクスチャは生成したドット絵。もらった画像はデザインの参考にするだけで、そのまま使わない。手描きにしたいときは `art/textures/` に同じ名前で置くと生成より優先される。
- 既存のアニメ・ゲームのキャラそのものは再現しない（参考にしたオリジナルにする）。

## 作業の進め方

- 変更したら必ず `./gradlew build`（GameTest も動く）を通してからコミットする。
- オーナーはゲーム内で見た目を確認する。ゲームで確かめてほしい点は、作業報告の最後に箇条書きで書く。
