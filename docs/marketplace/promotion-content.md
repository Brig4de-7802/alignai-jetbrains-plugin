# Promotion Content for Launch Day

Pre-written copy for note, X, Reddit. Customize with actual links before posting.

---

## note article (target ~1500-2500 chars, Japanese)

**タイトル候補**:
- 「JetBrainsにもCursor並みのAIレビューを。CLAUDE.md駆動のAlignAIを作った話」
- 「IntelliJに足りなかったAIレビューを2時間で作ってMarketplaceに出した」
- 「CLAUDE.md読んでくれるAIレビューがJetBrainsになかったので作った（$15で販売中）」

**本文構成**:

### 1. 背景（300字）
Cursor / Claude Codeの開発体験が爆速になった理由のひとつが、`CLAUDE.md` を読んで「うちのプロジェクトのルールに沿って」レビュー・提案してくれること。

ところがJetBrains勢にはこれが届いていない。JetBrains AI Assistantも、GitHub Copilotも、プロジェクト固有のルールには無頓着。Cursorに乗り換えたくても、Java/Kotlin/Rider派は離れられない。

### 2. つくったもの（300字）
**AlignAI** というJetBrainsプラグイン。
- プロジェクトルートの `CLAUDE.md` / `AGENTS.md` を読み込む
- 右クリ → "AlignAI: Review Current File" でClaude APIにルール込みで投げる
- 違反箇所が下部ツールウィンドウに表示、ダブルクリックで該当行にジャンプ
- BYOK（自分のAnthropic APIキーを使う）なので、こちらは$15買い切りだけ

### 3. なぜBYOKか（200字）
オペレーション負荷を最小化したかったから。
- APIコストはユーザー負担 → うちは値段を低く保てる
- AIクォータ管理不要 → サポートが楽
- 「重い処理なのに値段を上げない」が成立

### 4. 技術スタック・差別化（300字）
- Kotlin + Gradle 8.10 + IntelliJ Platform Plugin 2.1.0
- Anthropic API + prompt caching（ルール部分を5分間サーバキャッシュ → 連続レビューで最大90%オフ）
- 競合: JetBrains AI Assistant（ルール無視）、Copilot（ルール無視）、Continue（OSS、レビュー特化UIなし）
- 我が方の優位: MD駆動の深いコンテキスト解釈、レビュー専用UI

### 5. 売る場所と値段（200字）
JetBrains Marketplaceで $15 買い切り、30日無料試用つき。Marketplaceの審査が通り次第公開。

### 6. 開発時間・コスト（200字）
ブレスト → 設計書 → 実装計画 → サブエージェント駆動実装まで、Claude Code Opus 4.7（1M context）で約2時間。21コミット、13ユニットテスト、Plugin Verifier 0エラー。

### 7. リンク・締め（100字）
- Marketplaceページ: https://...（公開後）
- GitHub: https://github.com/...（OSS化未定）
- お試し: 30日無料、CLAUDE.mdさえあれば即動く

---

## X 投稿案（日本語、3本）

**Tweet 1（告知）**:
```
JetBrainsにCursor並みのCLAUDE.md駆動AIレビューがなかったので作った。
AlignAI、$15買い切りBYOK、Marketplaceに申請中。
Claude Code Opus 4.7で設計から実装まで2時間、21コミット、13テスト、Plugin Verifier 0エラー。
https://...
```

**Tweet 2（技術スレ用）**:
```
Anthropic prompt cachingでルール部分を5分キャッシュにしてあるので、連続レビュー時のトークン代が最大90%オフ。BYOKでも財布に優しい設計。
Kotlin + IntelliJ Platform 2024.2+、IC-242 / 243互換確認済。
```

**Tweet 3（販売プッシュ）**:
```
有料JetBrainsプラグイン個人開発、結局のところ「ニッチで深い問題」を「BYOKで運用負荷ゼロ」にすると$15で売れる、はず。
30日無料試用つき。Java/Kotlin/Rider派でCursorが羨ましかった人どうぞ。
```

---

## X 投稿案（English、3本）

**Tweet 1**:
```
JetBrains never got Cursor's CLAUDE.md-driven AI review workflow, so I built it.
AlignAI: $15 buy-once, BYOK Anthropic key, Marketplace submission in flight.
Designed → implemented in 2h with Claude Code Opus 4.7. 21 commits, 13 tests, 0 verifier errors.
```

**Tweet 2**:
```
Anthropic prompt caching keeps rule context cached server-side for 5 min — repeated reviews cost up to 90% less. BYOK pricing stays viable.
Kotlin, IntelliJ Platform 2024.2+. IC-242 + 243 verified compatible.
```

**Tweet 3**:
```
Niche + deep + zero-ops = $15 buy-once price works.
30-day free trial. If you're a Java/Kotlin/.NET dev who envied your Cursor friends, this is for you.
```

---

## Reddit posts

### r/IntelliJIDEA

**Title**: I built a CLAUDE.md / AGENTS.md-driven AI code reviewer for JetBrains — looking for feedback before Marketplace launch

**Body**:
> Hey r/IntelliJIDEA — long-time IntelliJ user, frustrated that I couldn't get Cursor-style "the AI actually reads our team's rule file" review inside my IDE.
>
> So I built **AlignAI**. It auto-detects `CLAUDE.md` / `AGENTS.md` / any custom rule file in your project, then asks Claude (via your own API key — BYOK) to review the current file or git diff strictly against those rules. Findings show in a dedicated tool window with severity colors and double-click-to-jump navigation.
>
> Open questions before I submit to Marketplace:
> 1. Is $15 buy-once the right anchor? Considered $4/mo as alternative tier.
> 2. Is the "rule file" abstraction enough? Or should I support `.aireview/prompt.md` for custom system prompts in v1.1?
> 3. Anyone interested in beta testing the zip? Happy to share.
>
> Repo / Marketplace links in comments when ready.

### r/Kotlin (after polishing)

**Title**: Show & Tell: AlignAI — a paid JetBrains plugin that runs Claude over your Kotlin code with your CLAUDE.md as the rule set

(Similar body, emphasizing Kotlin-specific use cases like Lombok refactoring rules, coroutine usage patterns, etc.)

---

## YouTube Shorts (30-60s)

**Hook (0-2s)**: "Cursor が羨ましかった JetBrains 民へ"
**Show (2-15s)**: 画面でAlignAI右クリ → ツールウィンドウに違反一覧
**Tell (15-40s)**: "CLAUDE.md読んで、Claudeでレビュー、自分のAPIキーで、$15買い切り"
**CTA (40-60s)**: "Marketplace検索: AlignAI、概要欄リンク"

zundamonナレーション + Remotion字幕で構成可能（既存パイプラインで作れる）。
