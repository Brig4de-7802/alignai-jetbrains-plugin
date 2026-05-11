# Marketplace Submission Checklist (v0.1)

## Assets to prepare manually before upload
- [ ] Plugin icon 40x40 SVG (already in src/main/resources/META-INF/pluginIcon.svg)
- [ ] Marketplace banner 1280x640 PNG (TBD — designer pass)
- [ ] 3-5 screenshots (1280x800, PNG): settings panel, tool window with findings,
      right-click menu, jump-to-line, file diff review
- [ ] 30-60s demo video / GIF (optional but recommended)

## Marketplace metadata
- [ ] Vendor account at https://plugins.jetbrains.com
- [ ] Plugin id `com.alignai.review` reserved
- [ ] Pricing model: $15 USD buy-once, 30-day trial enabled
- [ ] Categories: Code tools, AI
- [ ] Tags: code review, AI, Claude, Anthropic, CLAUDE.md
- [ ] Privacy policy URL hosted (mandatory for paid plugins)
- [ ] Support email mailbox configured

## Upload
1. Run `./gradlew buildPlugin` → `build/distributions/alignai-0.1.0.zip`
2. Upload via Marketplace dashboard
3. Mark as Paid, configure price tiers
4. Submit for review (1-5 business days typical)
