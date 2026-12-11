# otomo

プレイヤーについて歩くだけの「お供」MOB、赤い猫の**ジバシャン**と黄色い蜂の**はっち君**を追加する Minecraft MOD（Java版 26.4 / Fabric）。
お供は戦わず、どんなダメージも受けない。

- 計画と進み具合：[docs/COMPANIONS.md](docs/COMPANIONS.md)
- お供のデータ：[data/companions.json](data/companions.json)

## 遊び方

1. MOD を入れてワールドに入る（新しいワールドでも、いまのサバイバルのワールドでもよい）。
2. 2秒後に、ジバシャンとはっち君がそばにやってくる。これは最初の1回だけで、アイテムやコマンドは使わない。
3. 歩けばついてくる。12ブロック以上離れると、そばにワープしてくる。ネザーやエンドにも、死んで生き返ったときもついてくる。

## ビルド

Java 25 が必要。

```bash
python3 tools/generate.py
```

```bash
./gradlew build
```

`build/libs/otomo-<版>.jar` を、Fabric Loader と Fabric API を入れた `mods` フォルダに入れる。
