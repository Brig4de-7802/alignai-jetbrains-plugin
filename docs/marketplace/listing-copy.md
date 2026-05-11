# Marketplace Listing Copy

Copy-paste ready text for the JetBrains Marketplace plugin page.

## Tagline (short, max 80 chars)

> Cursor's CLAUDE.md-driven AI review, finally in JetBrains.

Alternative tagline candidates:
- Project-rule-aware AI code review for JetBrains. BYOK.
- AI code review that actually follows your team's rules.
- Your CLAUDE.md, your rules, your reviewer.

## Full description (HTML, ~500 words)

```html
<h2>AlignAI — AI code review driven by your project rules</h2>

<p><strong>Stop fighting generic AI reviewers.</strong> AlignAI reads your project's
<code>CLAUDE.md</code>, <code>AGENTS.md</code>, or a custom rule file, then asks
Claude to review the current file or git diff <em>strictly against those rules</em>.
The Cursor / Claude Code rule-driven workflow, finally available in JetBrains IDEs.</p>

<h3>Why AlignAI?</h3>
<p>JetBrains AI Assistant, GitHub Copilot Chat, and other AI assistants are great
at generic suggestions — but they don't know <em>your team's</em> rules. They will
happily suggest patterns your team has explicitly forbidden. AlignAI fixes that by
making your project rule file the source of truth.</p>

<h3>Features</h3>
<ul>
  <li><strong>Review Current File</strong> — right-click any file to get
      rule-aware findings in a dedicated tool window.</li>
  <li><strong>Review Git Diff</strong> — surface violations in your uncommitted
      changes before you commit.</li>
  <li><strong>Project rules</strong> — auto-detects <code>CLAUDE.md</code> /
      <code>AGENTS.md</code> in your project root, or set a custom path.</li>
  <li><strong>Bring Your Own Key</strong> — uses your Anthropic API key, stored
      encrypted in JetBrains Credentials Store. We never see your code; you pay
      only Anthropic for inference.</li>
  <li><strong>Prompt caching</strong> — rule text is cached server-side via
      Anthropic's prompt caching, so repeated reviews in the same session cost up
      to 90% less.</li>
  <li><strong>Model choice</strong> — pick Claude Haiku for cheap fast reviews,
      Sonnet for balance, or Opus for deep analysis.</li>
</ul>

<h3>How it works</h3>
<ol>
  <li>Open <em>Settings → Tools → AlignAI</em> and paste your Anthropic API key
      (BYOK — get one at console.anthropic.com).</li>
  <li>Drop a <code>CLAUDE.md</code> with your rules in your project root.</li>
  <li>Right-click any file → <em>AlignAI: Review Current File</em>.</li>
  <li>Findings appear in the AlignAI tool window. Double-click to jump to the line.</li>
</ol>

<h3>Privacy</h3>
<p>Your code is sent only to Anthropic's API and nowhere else. No telemetry, no
analytics, no third-party servers. Your API key stays in JetBrains' encrypted
PasswordSafe. <a href="PRIVACY_POLICY_URL">Privacy policy</a>.</p>

<h3>Supported IDEs</h3>
<p>All JetBrains IDEs on Platform 2024.2+ — IntelliJ IDEA, PyCharm, WebStorm,
PhpStorm, GoLand, Rider, RubyMine, CLion, DataGrip, RustRover, and AppCode.</p>

<h3>Pricing</h3>
<p>One-time purchase. 30-day free trial. After trial, you keep the version you
purchased forever — updates within the same major version are free.</p>

<h3>Support</h3>
<p>Issues and feature requests: <a href="GITHUB_URL">GitHub</a>.
Direct contact: <a href="mailto:SUPPORT_EMAIL">SUPPORT_EMAIL</a>.</p>
```

## Tags (max 10)

`code-review`, `AI`, `Claude`, `Anthropic`, `CLAUDE.md`, `agents`, `LLM`,
`refactoring`, `quality`, `team-standards`

## Categories

- Code tools
- Inspection
- (optional) Build tools

## Pricing

- Trial: 30 days, full functionality
- Individual: $15 USD one-time
- Optional alternative tier: $4 USD / month with continued updates beyond major versions

## Vendor information

- Vendor name: AlignAI
- Support email: support@alignai.example (update)
- Website URL: https://alignai.example (update)
- GitHub: https://github.com/USER/alignai-jetbrains-plugin (update)

## Screenshots needed (5 total, 1280x800 PNG)

1. **Settings panel** — API key, model dropdown, rule path filled in
2. **Tool window with findings** — clear table of violations with severity colors
3. **Right-click menu** — showing "AlignAI: Review Current File"
4. **Jump-to-line in action** — clicking finding, cursor positioned on flagged line
5. **Git Diff review** — Review Git Diff result over an uncommitted edit

## Banner (1280x640 PNG)

Suggested layout:
- Left half: AlignAI logo + tagline
- Right half: Screenshot of tool window with findings
- Bottom: "JetBrains Marketplace | $15 buy-once | 30-day trial"
