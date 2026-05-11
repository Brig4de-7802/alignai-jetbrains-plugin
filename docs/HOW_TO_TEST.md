# AlignAI 動作確認ガイド

## 状態（風呂中に準備済）

1. サンドボックスIDEがバックグラウンドで起動中。初回はIntelliJ IDEA Community本体（~700MB）+ Kotlin Pluginなどをダウンロードするので5-15分かかる。
2. 動作確認用サンプルプロジェクト `C:\Users\FFF\projects\alignai-test-sample\` を git init済で配置済。
   - `CLAUDE.md` に4ルール（no-null-throw / no-todo-comments / no-magic-numbers / no-println-in-production）
   - `src/main/kotlin/Bad.kt` がそれらに6箇所違反するKotlinサンプル

## 復帰後の手順

### Step 1: サンドボックスIDEのウィンドウ確認

タスクバーに "IntelliJ IDEA Community Edition" が起動済のはず。なければ、ターミナルで `./gradlew runIde --no-daemon` を再実行（このセッションの裏で既に走らせている）。

### Step 2: サンプルプロジェクトを開く

サンドボックスIDE で `File > Open` → `C:\Users\FFF\projects\alignai-test-sample\` を選択。

### Step 3: APIキー登録

`File > Settings > Tools > AlignAI`（macなら `IntelliJ IDEA > Settings`）。

- "Anthropic API key" にあなたのキー（`sk-ant-...`）を貼り付け
- Model はデフォルトの `claude-sonnet-4-6` でOK（コスト最適）
- Rule file は空欄でOK（CLAUDE.mdが自動検出される）
- `Apply` → `OK`

### Step 4: Review Current File 実行

Projectビューで `Bad.kt` を右クリック → `AlignAI: Review Current File`。

下部に「AlignAI」ツールウィンドウが開いて "Reviewing src/main/kotlin/Bad.kt…" と表示される。
数秒〜十数秒後に違反一覧が表示される。

**期待される表示例**:

| Severity | File:Line | Rule | Message |
|---|---|---|---|
| ERROR | src/main/kotlin/Bad.kt:9 | no-null-throw | Throwing NullPointerException is forbidden |
| WARN | src/main/kotlin/Bad.kt:12 | no-todo-comments | TODO comment should be a tracked issue |
| WARN | src/main/kotlin/Bad.kt:15 | no-println-in-production | Use logger instead of println |
| INFO | src/main/kotlin/Bad.kt:21 | no-magic-numbers | Magic number 1500 should be a constant |
| ... | ... | ... | ... |

検出件数や行番号はモデル判断で多少ズレる可能性あり。

### Step 5: ダブルクリックで該当行ジャンプ確認

ツールウィンドウのいずれかの違反行をダブルクリック → エディタが `Bad.kt` を開いてその行にジャンプするはず。

### Step 6: Review Git Diff の動作確認

`Bad.kt` を1箇所編集（例: `throw NullPointerException("user not found")` を `throw IllegalStateException("user not found")` に変更）して保存。

`Find Action` (Ctrl+Shift+A) → "AlignAI: Review Git Diff" を入力 → Enter。
ツールウィンドウに差分に対するレビュー結果が表示される。

### Step 7: APIキー未設定時の挙動確認

`Settings > Tools > AlignAI` で API key を空に → Apply。
`Bad.kt` を右クリ → `AlignAI: Review Current File` → ダイアログで「Set your Anthropic API key in Settings > Tools > AlignAI.」と警告表示されることを確認。

## トラブルシューティング

### サンドボックスIDEが起動しない

```bash
cd "C:/Users/FFF/projects/alignai-jetbrains-plugin"
./gradlew runIde --no-daemon --info
```
ログをチェック。よくある原因: ポート競合、メモリ不足、SDK部分ダウンロード失敗（`build/idea-sandbox/` を削除して再実行）。

### "AlignAI" がメニューに出ない

`Settings > Plugins > Installed` で "AlignAI" が有効か確認。`Restart IDE`。

### APIキーは正しいのにエラー

ツールウィンドウのステータスバーに表示されるエラーメッセージを確認。よくある原因: ネットワーク、レート制限、モデルID typo。

### 検出がゼロ件

ルール部分のプロンプトキャッシュが効きすぎている可能性あり。`Settings > Tools > AlignAI > Rule file` に明示的に `CLAUDE.md` と入れて再実行。

## 公開ステップ（動作確認OKの後）

1. https://plugins.jetbrains.com/author でベンダーアカウント作成
2. `docs/marketplace/submission-checklist.md` のチェック項目を埋める
3. `build/distributions/alignai-0.1.0.zip` をアップロード
4. Paidに設定（$15買い切り、30日試用ON）
5. 審査 1-5営業日待ち
