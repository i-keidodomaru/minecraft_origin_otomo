# otomo

プレイヤーについて歩くだけの「お供」MOBを2体追加する Minecraft MOD（Java版 26.4 / Fabric）。
お供は戦わず、どんなダメージも受けない。

- 計画と進み具合：[docs/COMPANIONS.md](docs/COMPANIONS.md)
- お供のデータ：[data/companions.json](data/companions.json)

## 遊び方

1. クリエイティブの「お供」タブから呼び鈴を取る。
2. 呼び鈴を右クリックすると、お供がやってくる（使った人が飼い主）。
3. 歩けばついてくる。12ブロック以上離れると、そばにワープしてくる。

## ビルド

Java 25 が必要。

```bash
python3 tools/generate.py
```

```bash
./gradlew build
```

`build/libs/otomo-<版>.jar` を、Fabric Loader と Fabric API を入れた `mods` フォルダに入れる。
