# Roadmap

Where the app is, what comes next, and what is planned for later. Design decisions behind each
piece live in `CLAUDE.md`; this file tracks order and status.

```
✅ Capture ──▶ ✅ Categorize ──▶ ✅ Catch-up ──▶ ✅ Insights ──▶ ⏳ Release prep ──▶ 🚀 First install
 parser,        queue, picker,    first-run       theme, history,  signing key,
 receiver,      quick picks,      setup, inbox    monthly charts,  real-device
 ingest         merchant memory   backfill,       manual add       check
                                  daily sweep
```

Status: ✅ done · ⏳ in progress · ⬜ not started

## Done

| # | Milestone | What it delivers |
|---|---|---|
| 1 | ✅ M-Pesa parser | SMS body → transaction, unit-tested against real (anonymized) samples |
| 2 | ✅ Receiver and notification | Each M-Pesa SMS is parsed and prompts for a category |
| 3 | ✅ Storage and categorizing | Room database, uncategorized queue, category picker, notification quick picks |
| 4 | ✅ Smart picks | Merchant memory first, then most-used categories, behind `CategorySuggester` |
| 6 | ✅ Setup and backfill | First-run setup (permissions, first import of 0/7/14/30 days, battery), inbox sweep on app open and daily |
| — | ✅ Original message | Each transaction keeps its full SMS; "Show original message" in the picker shows it (selectable) |
| — | ✅ Day spending in History | Each day heading shows what the day spent: money out, uncategorized included, plus M-Pesa fees, named on a second line ("incl. Ksh52.00 M-Pesa fees"). Withdrawals and money received don't count; days that spent nothing show no amount. |

## Milestone 5: insights ✅

Built in slices; each one is usable on its own.

| Slice | Status | What it delivers |
|---|---|---|
| **5a. Theme, navigation, history** | ✅ | Maroon & Latte (light) and Cocoa Night (dark) themes with a light/dark switch; bottom tabs (To categorize · History · Insights); a history list where any transaction can be re-categorized |
| **5b. Monthly insights** | ✅ | A month's categorized totals, largest first, with a hand-drawn donut, a month switcher and a count of uncategorized transactions. Money in/out comes in 5e. |
| **5b+. Category drill-down** | ✅ | Tapping a category in Insights (e.g. October › Savings) opens a full screen listing that month's transactions in that category, grouped by day like History. Tapping one opens the usual picker to re-file it or see its original message. Read-only over existing data: nothing new is stored. Donut slices aren't tappable for now (too small to hit reliably). |
| **5c. Manual add** | ✅ | Spending that never sends an SMS. A floating "+ Add spending" button on every tab opens a form: amount, optional "what for", paid with Cash / Card / Other, when (defaults to now), and category, picked right there (merchant memory pre-selects it). Saved straight to History and Insights, with no queue or notification; a brief "Saved Ksh450.00 · Food [View]" confirmation shows it worked, since the queue list itself doesn't change. Manual entries can be edited and deleted; M-Pesa entries can only be re-categorized. |
| **5d. Unparsed messages** | ✅ | A screen listing receipts the parser couldn't read, reached from a banner on To categorize that only shows when there are some. Each one offers "Add as spending" (the entry takes the message's code, so it can only exist once; afterwards the card shows "Added as …" and offers Edit) and "Dismiss". Dismiss marks it dismissed rather than deleting it, or the sweep would bring it back. No phone notification for unreadable messages, and no Share button for now. |
| **5e. Money in / out** | ✅ | Every transaction has a direction: **in**, **out**, or **transfer** (moved between the user's own pockets; counted in neither), defaulted by type in `insights/Direction.kt`: RECEIVED and FULIZA_DRAWDOWN are in; WITHDRAW is a transfer (the manual cash entries are the spending, so nothing is counted twice); everything else, and manual entries, is out. Insights has a Money out / Money in switch, each with its own category breakdown and drill-down, plus the month's net (categorized only, so it equals the two totals shown). A Fuliza payment, borrow and repayment net to the payment plus the fee. Directions are defaults only, not editable per transaction. |
| **5f. M-Pesa fees** | ✅ | Money out has an "M-Pesa fees" line after the categories (a muted slice in the donut), counted in its total and in the net, so both match what actually left. Categories keep matching their messages. Fees are every transaction cost, categorized or not, **except** the Fuliza access fee, which the repayment already includes (957.93 = 948.44 + 9.49). A withdrawal's fee counts even though the withdrawal itself is a transfer. Tapping the line shows where the number comes from: each fee, largest text first, with the transaction it was charged on, plus a note giving the month's Fuliza access fees and why they aren't listed. A share that rounds to 0% reads "<1%". |
| **5g. Transfers view** | ✅ | Insights gets a third option beside Money out and Money in: **Transfers**, money moved between the user's own pockets (today only withdrawals: M-Pesa to cash). Categorized like the other two (e.g. "Cash"), with the same breakdown, donut and drill-down, so the withdrawal prompt now has a purpose. Transfers still count in neither money out, money in nor the net; a withdrawal's fee stays in money out's fees line. Leaves room for savings deposits (e.g. Ziidi) to become transfers once rules exist. |

## Now: before the first real install

| Item | Status | Why |
|---|---|---|
| Release signing key, backed up | ✅ key created and in GitHub secrets (backup: keep a copy off this Mac) | Android only installs an update over an app signed with the same key. Losing the key means uninstalling, which wipes the data. |
| Release build and APK size check | ✅ 8.1 MB | Partial R8 shrinking crashed the release at startup, so release builds are no longer shrunk: they run the same code as the tested debug build |
| Real-device check (Samsung) | ⬜ during the first week of use | Real Safaricom SMS delivery, notification behaviour, and Samsung's "Never sleeping apps" steps can't be tested on the emulator. No test phone: the 3-day sweep means a missed notification never loses a transaction, and the updater ships fixes. |
| **App icon** | ✅ the maroon donut (design canvas "Icon A") | An adaptive icon (maroon background, four-colour ring, one-colour layer for themed icons), so it suits Samsung's icon shapes. |
| **Auto-update** | ✅ v1.0 → v1.1 checked on the emulator: banner, one-time "allow from this source", install prompt, data kept | Must ship in the first installed version, or that version can't update itself. Sideloaded apps can't update silently: Android always asks the user to tap "Install". Shape: each signed APK is published as a GitHub Release; the app checks the latest release on open (or daily), and offers "Update available" → download → Android's install prompt. Needs the `INTERNET` permission (contacting GitHub only, sending no data) and `REQUEST_INSTALL_PACKAGES`. Every update must be signed with the same release key. The repo must be public before the first install, or the app can't read its releases. Chosen over Obtainium (a second app for the user to understand) and sending APKs by hand (kept as the emergency fallback). |
| **Remote first install** | ⏳ guide written (`docs/INSTALL.md`); the install itself is left | The one manual install, done remotely over a video call: the user downloads the APK from the GitHub Release; the in-app updater handles every install after it. Play Protect may block a downloaded app that asks for SMS permissions, so the guide covers Samsung Auto Blocker, "Install unknown apps", and pausing Play Protect scanning (then turning it back on, and choosing "Keep" if it later flags the app). Optional: a tester in Kenya tries a download install and one in-app update first, to learn which blocks appear. |
| **Startup-crash safety net** | ✅ checked on the emulator with a simulated startup crash | A release that crashes on launch can't reach the update banner. `UpdateActivity` runs in its own `:updater` process with plain views, reached from the update notification and a "Check for updates" long-press shortcut on the icon. The installer's file provider lives in that process too, since reading the APK must not start the crashing main process. Fallback: send the fixed APK by hand; it installs over the broken one and keeps the data. |
| **CI: tests on every push** | ✅ `.github/workflows/tests.yml` runs the unit tests on every push and pull request | A GitHub Actions workflow running `./gradlew :app:testDebugUnitTest` on push and pull request, on GitHub's machines (no load on the dev Mac). |
| **CI: releases from tags** | ✅ `.github/workflows/release.yml` | Pushing a tag `v<versionName>` runs the tests, builds and signs the APK, and publishes it with `version.txt` as a GitHub Release (see README, "Releasing"). |

## Later

| Feature | Notes |
|---|---|
| **Trend charts** | Spending over months, with tapping and scrolling. A chart library (Vico, ~1 MB, no extra dependencies beyond Compose) is the likely choice here; ask before adding it. |
| **Sync / export** | Target undecided: Google Sheet, a hosted database, or none. Rules for whichever is chosen are in `CLAUDE.md`. |
| **Auto-categorization rules** | User-made rules such as "counterparty is X (optionally: and type is SENT/RECEIVED/…) → category Y". In `TransactionIngest`, after parsing and saving: if a rule matches, assign its category with no notification; otherwise notify as usual. Rules are the user's own decisions, so this doesn't conflict with suggesters never auto-assigning. Pure Kotlin matching on parsed fields, not raw text; list, edit and delete in settings; a natural entry point is "Always file this here" when categorizing. |
| ↳ First use case: Ziidi | Ziidi (M-Pesa money market fund) can auto-save a percentage of each payment as its own coded message ("sent to ZIIDI"), which parses as SENT. Until rules exist, file it under "Savings" and merchant memory remembers it. With rules: ZIIDI + SENT → savings deposit, ZIIDI + RECEIVED → savings withdrawal. Match the counterparty, not the word "Ziidi" (most messages carry a Ziidi promo tail), and confirm the real wording first: "for account" would make it PAYBILL. |
| **Re-read unreadable messages after a parser update** | Run each unreadable message through the new parser. Still unreadable: leave it. Now readable: replace the entry the user typed by hand from it (same transaction code; type MANUAL, source M-Pesa) with the parsed facts (amount, fee, counterparty), keep their category, and mark the message resolved. Needs a deliberate "upgrade" write, since the normal insert skips existing codes. |
| **Import older messages** | A settings option to pull in history beyond the first import. Reuses the backfill; duplicates are skipped by transaction code. |
| **Uncategorized reminder** | A gentle "3 transactions waiting" nudge if items sit uncategorized for a day or so |
| **Model-based suggestions** | For merchants with no history; on-device first, since this is financial data. Suggests only, never assigns. |

## Open questions

| Question | Affects |
|---|---|
| How should user-editable rules fit with the direction defaults (5e)? Parsing stays in code; interpretation (direction, category, whether to prompt) should become rules seeded with the defaults. | Rules |
| Where should data sync to, if anywhere? | Sync / export |
| Can the user change one transaction's direction by hand, or is that left to rules? | Rules |
