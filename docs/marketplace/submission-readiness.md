# Marketplace Submission Readiness

Status of every Marketplace requirement, as of 2026-05-12.

## ✅ Code & packaging

- [x] Plugin builds: `build/distributions/alignai-0.1.0.zip` (3.4 MB)
- [x] Plugin manifest valid (`META-INF/plugin.xml`)
- [x] Vendor name, email URL declared
- [x] Description with HTML formatting
- [x] Change notes for 0.1.0
- [x] `since-build` / `until-build` set (242 / 243.*)
- [x] Plugin verifier passes (0 errors, 1 acceptable warning) against IC-2024.2 + IC-2024.3
- [x] Plugin icon SVG at 40×40 (`META-INF/pluginIcon.svg`)
- [x] All 13 unit tests pass
- [x] Compile clean on Kotlin 2.0.20 + IntelliJ Platform 2024.2.5

## ⏳ Manual verification (user, ~30 min)

- [ ] Sandbox IDE smoke test (run `./gradlew runIde`, walk through HOW_TO_TEST.md)
- [ ] API key entry persists across restarts
- [ ] Review Current File returns real findings on the sample project
- [ ] Double-click navigation works
- [ ] Review Git Diff works on an edited file
- [ ] Warning dialog when API key is unset

## ⏳ Vendor / Marketplace account (user, ~15 min)

- [ ] Create JetBrains Marketplace vendor account at https://plugins.jetbrains.com/author
- [ ] Reserve plugin id `com.alignai.review`
- [ ] Set up vendor profile (logo, description, support email)
- [ ] Set up Stripe / payment for paid plugins

## ⏳ Required URLs (user)

- [ ] **Privacy policy URL** — host `docs/marketplace/privacy-policy.md` somewhere public
  - Option A: GitHub Pages on the repo
  - Option B: a paragraph on a personal site
  - Option C: Notion public page
  - Note: Marketplace will not approve paid plugins without a privacy policy URL
- [ ] **Support email** — set up mailbox or alias (e.g. `support@yourdomain.com`)
- [ ] **Vendor website URL** (optional but recommended)

## ⏳ Visual assets (user, ~1-2 hours design pass)

- [ ] **Marketplace banner** — 1280×640 PNG (or 800×400 SVG)
- [ ] **Screenshots** — 5× PNG, 1280×800 recommended:
  1. Settings panel
  2. Tool window with findings table
  3. Right-click menu showing the action
  4. Editor with cursor positioned after jump-to-line
  5. Git Diff review result
- [ ] **(Optional) Short demo GIF/video** — 30-60s, visible on listing

(Can ship without screenshots; Marketplace allows uploading later. Banner is required for visual visibility but not blocking submission.)

## ⏳ Pricing setup (user)

- [ ] Set up paid plugin in vendor dashboard
- [ ] Configure $15 USD buy-once tier
- [ ] (Optional) Configure $4 USD / month subscription tier
- [ ] Enable 30-day free trial
- [ ] Set up tax/withholding (vendor's responsibility)

## ⏳ Submission

- [ ] Upload `build/distributions/alignai-0.1.0.zip`
- [ ] Fill in listing copy (use `docs/marketplace/listing-copy.md` as source)
- [ ] Set tags: `code-review`, `AI`, `Claude`, `Anthropic`, `CLAUDE.md`, etc.
- [ ] Categorize under "Code tools" + "Inspection"
- [ ] Submit for review
- [ ] Wait 1-5 business days for Marketplace team approval
- [ ] Address any feedback from reviewers

## ⏳ Launch day (user)

- [ ] Post note article (draft in `docs/marketplace/promotion-content.md`)
- [ ] Post 3× X/Twitter (JP + EN drafts in promo doc)
- [ ] Post Reddit r/IntelliJIDEA + r/Kotlin
- [ ] (Optional) Upload YouTube Short
- [ ] Update `MEMORY.md` to reflect launch status

## Time estimate to launch

Best case (all assets ready, account exists): **same day after sandbox test passes**
Typical (need to set up vendor + assets): **2-4 days of part-time work**
Marketplace review: **1-5 business days** after submission

## After launch

Track in a simple spreadsheet:
- Daily downloads
- Trial → paid conversions
- Support tickets
- Crash reports (via Marketplace dashboard)

After 30 days: post-launch retro, decide v1.1 priorities from `docs/ROADMAP_V1_1.md`.
