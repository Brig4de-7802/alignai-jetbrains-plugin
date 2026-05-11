# AlignAI — JetBrains AI Code Review Plugin 設計書

**作成日**: 2026-05-11
**ステータス**: ブレスト完了・実装計画前
**作成者**: FFF + Claude (Opus 4.7)

---

## 1. 概要

**AlignAI**（仮称、別案: Pact Reviewer）は、プロジェクトの `CLAUDE.md` / `AGENTS.md` / カスタム規則ファイルを読み込み、Claude API で意味解釈型のコードレビューを行う JetBrains 製 IDE 向け有料プラグイン。

### 1.1 一行説明

> プロジェクトのチーム規則を読み込んで、Claude API で AI コードレビューする JetBrains プラグイン。BYOK・買い切り $15。

### 1.2 コアバリュー

- JetBrains AI Assistant や GitHub Copilot は **プロジェクト固有の規則を深く理解しない**。ここが市場の空隙。
- Cursor / Claude Code は CLAUDE.md 駆動で爆発的に伸びたが、JetBrains 勢はその恩恵を受けていない。
- 本プラグインは「Cursor 流の MD 駆動 AI レビューを JetBrains 上で再現する」だけの単機能で、これに特化する。
- BYOK（ユーザーが自身の Claude API キーを使用）なので、運用負荷ほぼゼロ・1人で売って回せる。

### 1.3 ユーザーシナリオ

1. プロジェクト root に `CLAUDE.md`（または `AGENTS.md`、`.aireview/rules.md`）を配置
2. コード編集後、右クリック → `AlignAI: Review Current File` を実行
3. ツールウィンドウに違反箇所のリスト（重大度別）と修正提案が表示される
4. リスト項目をクリックすると該当行へジャンプ

---

## 2. ターゲット・市場ポジショニング・収益化

### 2.1 ターゲットユーザー

- JetBrains IDE をメインに使う **個人開発者・趣味開発者**
- IntelliJ IDEA / PyCharm / WebStorm / GoLand / Rider 等の全 IDE 横断対応
- Cursor / Claude Code に乗り換えづらい言語層: Java/Kotlin/.NET/Python データサイエンス系
- 既に Claude API キーを持つ、または取得可能な開発者

### 2.2 市場推定（控えめ）

- JetBrains 全有料ユーザー: 数百万人
- うち AI ツール併用層: 20-30%
- BYOK を許容する開発者層: その中の 5-10%
- 価格 $15 買い切り想定、初年度 200-500 本販売目標 = $3,000-7,500

### 2.3 競合との位置取り

| 競合 | 強み | 弱み（差別化ポイント） |
|---|---|---|
| JetBrains AI Assistant | IDE 純正・統合 | プロジェクト規則を深く読まない |
| GitHub Copilot Chat | 完成度高い | 同上 + プロジェクト固有ルール無視 |
| Continue (OSS) | 無料・柔軟 | レビュー特化UIなし・MD ルール読まない |
| Cline for JetBrains | エージェント型 | レビュー単機能ではない・トークン消費激しい |
| Cursor / Claude Code | MD 駆動最強 | JetBrains で使えない（VS Code/CLI 限定） |

**ポジショニング**: "Cursor / Claude Code の MD 駆動レビューを、JetBrains で。"

### 2.4 収益化モデル

- **メイン**: $15 買い切り（1ライセンス・無期限利用、メジャー以外の更新無料）
- **サブ**: 月額 $4 / 年額 $40 サブスク（無期限更新付き）
- 試用: JetBrains Marketplace 標準の 30日無料試用
- 配布: JetBrains Marketplace（一次） + 自社 LP（宣伝・補助）

---

## 3. MVP 機能スコープ

### 3.1 v0.1 (MVP・最小販売可能版)

これだけ作って即販売開始。

**機能 1: 設定パネル** (`Settings > Tools > AlignAI`)
- Claude API キー入力欄（IDE の `PasswordSafe` で暗号化保存）
- 使用モデル選択（`claude-sonnet-4-6` / `claude-haiku-4-5` / `claude-opus-4-7`）
- ルールファイルパス指定欄（デフォルト: `CLAUDE.md` / `AGENTS.md` を自動検出）

**機能 2: コマンド 2 種** (メニュー + キーボードショートカット割当可)
- `AlignAI: Review Current File` — 現在開いているファイル全体を Claude に送信
- `AlignAI: Review Git Diff` — 直近の uncommitted diff のみ送信

**機能 3: ツールウィンドウ表示**
- 違反箇所一覧（重大度 ERROR / WARN / INFO で色分け）
- 各項目: ファイル:行番号、違反ルール、説明、修正提案コード
- 項目クリックで該当行へエディタジャンプ

**機能 4: ライセンス検証**
- JetBrains Marketplace 標準の paid plugin license check
- 30日試用期間も Marketplace 標準対応で吸収

### 3.2 v0.1 で作らない（YAGNI で削る）

- 自動修正適用ボタン → v1.1
- ルール違反の inline gutter 表示 → v1.1
- 過去レビュー履歴 → IDE 再起動で消えてよい
- 多言語 UI → 英語のみ（ルール内容自体は多言語可）
- カスタムプロンプトテンプレート → v1.1
- pre-commit / save 時自動トリガー → v2.0
- チーム共有設定 → v2.0

### 3.3 v1.1 計画（フィードバック後）

- 修正提案の Apply ボタン
- ルール違反の inline 警告（gutter icon）
- カスタムプロンプトテンプレート（`.aireview/prompt.md`）

### 3.4 v2.0 計画（大規模拡張・有料アップグレード対象）

- pre-commit 連動オプション
- ローカル LLM（Ollama / LM Studio）対応
- チームライセンス・規則共有

---

## 4. アーキテクチャ

### 4.1 技術スタック

| 項目 | 選択 |
|---|---|
| 言語 | Kotlin |
| ビルド | Gradle + IntelliJ Platform Gradle Plugin 2.x |
| IDE SDK | IntelliJ Platform SDK 2024.2+ |
| HTTP クライアント | OkHttp（IDE 内バンドル済を使用） |
| Markdown パース | CommonMark Kotlin |
| ライセンス | JetBrains Marketplace `LicensingFacade` |

### 4.2 コンポーネント設計（単方向依存・小さく分離）

```
ui/                       ← ツールウィンドウ・設定パネル
  ReviewToolWindow.kt
  SettingsConfigurable.kt

actions/                  ← IDE コマンド
  ReviewFileAction.kt
  ReviewDiffAction.kt

core/                     ← ビジネスロジック（IDE 非依存・テスト容易）
  RuleLoader.kt              # CLAUDE.md / AGENTS.md 検出・読込
  PromptBuilder.kt           # ルール + コード → プロンプト組み立て
  ReviewRunner.kt            # オーケストレーション

infra/                    ← 外部 I/O
  ClaudeApiClient.kt         # Anthropic API 呼び出し（OkHttp）
  CredentialsService.kt      # API キーの安全保管（PasswordSafe）

domain/                   ← データ型
  ReviewFinding.kt           # 違反項目
  Severity.kt
  RuleSet.kt
```

### 4.3 処理フロー

```
[ユーザー: Review Current File 実行]
  → ReviewFileAction
  → ReviewRunner
    ├ RuleLoader が CLAUDE.md / AGENTS.md を読み込む
    ├ PromptBuilder が「ルール + 対象コード」を組み立て
    ├ ClaudeApiClient が Anthropic API を叩く
    │   ※ ルール部分は prompt cache で 5 分間キャッシュ
    └ レスポンスを ReviewFinding[] にパース
  → ReviewToolWindow に表示
```

### 4.4 Prompt Caching 最適化

- ルール部分（CLAUDE.md 内容）を Claude API の **prompt cache** に乗せる
- 同一セッション内の連続レビューでルール部分のトークン料金が最大 90% オフ
- ユーザーの API 請求を下げる = 競合より使いやすい・推奨されやすい

### 4.5 セキュリティ

- API キーは IDE の `PasswordSafe`（IntelliJ Credentials Store）で暗号化保存
- プロジェクトコードは Anthropic API への送信のみ、ローカルファイル書き出し禁止
- レビュー結果はメモリ内のみ保持、ディスク永続化なし
- API エンドポイントは Anthropic 公式（`api.anthropic.com`）固定

---

## 5. ロードマップ

| フェーズ | 期間 | 内容 | ゴール |
|---|---|---|---|
| Phase 0 | 1-2週 | プロジェクト雛形・SDK 学習・サンプル動作 | "Hello World" プラグイン稼働 |
| Phase 1 | 2-3週 | MVP 機能実装（コマンド・設定・ツールウィンドウ） | ローカル動作確認 |
| Phase 2 | 1週 | テスト・ドキュメント・LP・スクショ・デモ動画 | Marketplace 申請可能 |
| Phase 3 | 2-4週 | Marketplace 審査待ち + 並行宣伝（X/note/Reddit） | 公開・初売り |
| Phase 4 | 継続 | フィードバック吸収 → v1.1 リリース | 月10-50本販売 |

---

## 6. 並行宣伝チャネル

- **note**: 「JetBrains で Cursor 並みの AI レビューを作った話」体験記（既存 note ¥490 価格帯）
- **X**: 開発過程ツイート（buildinpublic ハッシュタグ・スクショ・GIF）
- **Reddit**: `/r/IntelliJIDEA` `/r/Kotlin` `/r/Jetbrains` に告知投稿
- **YouTube Shorts**: デモ動画 1 本（既存 yt-shorts / zunda-song パイプライン流用可）

---

## 7. リスクと対策

| リスク | 影響度 | 対策 |
|---|---|---|
| Marketplace 審査落ち | 高 | 公式ガイドライン熟読、サンプルプラグイン構造に準拠 |
| JetBrains AI Assistant が同機能を追加 | 中 | MD 駆動・規則カスタマイズで明確に差別化、料金優位（買い切り vs サブ） |
| Kotlin / Gradle 学習コスト | 中 | Claude Code で執筆、公式テンプレ採用、IntelliJ Platform Plugin Template リポジトリから派生 |
| 販売スピード | 中 | BYOK で価格抑制、Free Trial 設定、note/X 自家配信で初期流入確保 |
| Claude API の仕様変更 | 中 | infra/ClaudeApiClient で抽象化、モデル切替を UI で対応 |
| ユーザーサポート負荷 | 低 | BYOK で API トラブル切り分け済、FAQ + GitHub Issue で対応 |

---

## 8. 成功指標 (KPI)

- **Phase 3 終了時**: Marketplace 公開、初週 5-10 本販売
- **3ヶ月後**: 累計 100 本販売 (= $1,500)
- **6ヶ月後**: 累計 250-400 本販売 (= $3,750-6,000)
- **継続率**: 月額サブスクは初月解約 < 20% を目標

---

## 9. 未決事項（実装フェーズで決める）

- プラグイン正式名称（AlignAI / Pact Reviewer / その他候補から選定）
- アイコン / ロゴデザイン
- LP の URL・配色
- サポート用 Email / GitHub Issue 運用方針
- ローカリゼーション戦略（v1.x で日本語 UI 追加するか）

---

## 10. 参考資料

- JetBrains Marketplace 有料プラグインドキュメント: https://plugins.jetbrains.com/docs/marketplace/paid-plugins.html
- IntelliJ Platform SDK 開発ガイド: https://plugins.jetbrains.com/docs/intellij/developing-plugins.html
- Anthropic API Prompt Caching: https://docs.anthropic.com/en/docs/build-with-claude/prompt-caching
- IntelliJ Platform Plugin Template: https://github.com/JetBrains/intellij-platform-plugin-template
- 競合プラグイン参考: JPA Buddy / GitToolBox Pro の Marketplace ページ
