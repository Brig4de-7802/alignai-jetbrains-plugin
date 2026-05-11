# 風呂上がり Welcome Back

風呂中に全部やった作業の総括 + 次にやることだけ書いておく。

---

## 状態: サンドボックスIDE起動済み

`./gradlew runIde` がバックグラウンドで実行中、IntelliJ IDEA Community（AlignAI同梱）のウィンドウがどこかに開いてるはず。タスクバーから探して。

**もし見つからなければ**:
```bash
cd C:/Users/FFF/projects/alignai-jetbrains-plugin
./gradlew runIde --no-daemon
```
で再起動可能（IDE再ダウンロードは不要、キャッシュ済み）。

---

## 風呂中にやった追加作業（コミット5本）

| コミット | 内容 |
|---|---|
| `1547fb4` | プラグインアイコン洗練（チェックマーク追加）+ v1.1ロードマップ |
| 直前 | サブミッション準備チェックリスト + 言語別CLAUDE.mdサンプル3種 |

新規ドキュメント:
- `docs/HOW_TO_TEST.md` — Step-by-stepの動作確認手順 ← **これを見てテストして**
- `docs/marketplace/listing-copy.md` — Marketplace用記述・タグ・カテゴリ
- `docs/marketplace/privacy-policy.md` — プライバシーポリシー全文（公開必須）
- `docs/marketplace/promotion-content.md` — note記事/X×3案/Reddit案/Shorts台本
- `docs/marketplace/submission-readiness.md` — 公開前チェックリスト全項目
- `docs/sample-rules/CLAUDE-{kotlin,python,typescript}.md` — 顧客向けテンプレ
- `docs/ROADMAP_V1_1.md` — v1.1〜v2.0の機能計画

サンプル動作確認用プロジェクト:
- `C:/Users/FFF/projects/alignai-test-sample/` (git init済、CLAUDE.md+Bad.kt配置済)

---

## 今すぐやること（30分でMVP動作確認完了）

1. **サンドボックスIDEで** `File > Open` → `C:/Users/FFF/projects/alignai-test-sample/`
2. **Settings > Tools > AlignAI** にAnthropic APIキー貼付
3. **Project view で `Bad.kt` 右クリ** → `AlignAI: Review Current File`
4. 下部ツールウィンドウで違反一覧確認（期待値はサンプルプロジェクトの`README.md`参照）
5. 違反行ダブルクリック → エディタが該当行にジャンプすれば合格

詳細は `docs/HOW_TO_TEST.md`。

---

## 今夜中にやれるならMarketplace提出も完走可能

最短ルート:
1. ↑の動作確認OK
2. `docs/marketplace/submission-readiness.md` の "User" 項目を順番に消化
   - JetBrains Marketplaceベンダーアカウント作成（15分）
   - プライバシーポリシーをどこかに公開（GitHubのGistなら3分）
   - サポートメール用意（既存メールの+エイリアスでOK）
   - アイコン+スクショ準備（スクショは動作確認のついでに撮れる）
3. `build/distributions/alignai-0.1.0.zip` をアップロード
4. 価格 $15 + 30日試用に設定、Submit
5. 審査 1-5営業日

審査通れば年内に最初の$15売上が立つ。

---

## 細かい注意

- buildPluginを再実行する場合、まず実行中のサンドボックスIDEを閉じる必要あり（jarファイルがロックされる）
- 現在のzipはアイコン更新前のもの。最終公開前にIDE閉じてから`./gradlew buildPlugin`で再ビルドすると新アイコン版になる
- Git4Idea APIをProcessBuilder経由で回避してるので、`git`がPATHにないと"Review Git Diff"が動かない（Git Bashが入ってるので問題なし）

---

## メモリ登録済み

`project_alignai_jetbrains` として MEMORY.md に登録済み。
別セッションで「AlignAIの続き」「Marketplace提出」と言えばコンテキスト復元できる。
