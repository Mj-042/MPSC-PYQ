# Sahyadri Quest — MPSC PYQ

Offline Android app for MPSC prelims previous-year questions (PYQs).
**4,749 questions** with Marathi/English toggle, detailed explanations,
Smart Mission, Survival, Speed Round (36 sec/question), Flashcards,
confidence-based revision, achievements and plain-language insights.
Works fully offline. No account, no internet permission.

Built by MJ with love.

## Features

- **4,749 PYQs** — Polity 795, Geography 796, History 725, Economics 612,
  General Science 892, Reasoning & Maths 574, Current Affairs 355.
  Every question appears once, tagged with all its exam appearances
  (exam + year). 55 year-wise papers (Group C / Group B / Rajyaseva / Other)
  with Practice and Self-check (+1 / −0.25) modes.
- **Marathi/English per-question language switch** — changes only that
  question (stem, options, match pairs, explanations), never the whole app.
- **Detailed explanations** — short explanation, full detailed book
  explanation (2,801 questions), Elimination Strategy, Memory Trick and
  Exam Trap, all closed by default behind expandable cards, point-wise
  formatted with tables and highlighted key facts.
- **Match-the-following draw-lines** — tap or drag to connect Column A–B,
  Check matches, Show correct lines, Undo/Clear (271/273 checkable).
- **Smart Mission** — daily adaptive set (custom target 1–200 and mix:
  Balanced / Weak-heavy / New-heavy / Revision-heavy) with exam countdown,
  plan tiles and quest-path progress.
- **Confidence system** — Blind spot / Lucky / Shaky / Sure after answering
  genuinely drives the revision queue, Smart Mission order, flashcard due
  dates and mastery credit. No pill is pre-selected.
- **Arena** — Survival (3 lives), Speed Round (36 seconds per question),
  Flashcards (flip cards, match tables, Again/Hard/Good/Easy ratings),
  Weak topics, Retry wrongs, Focus Timer.
- **Journey** — level/XP quest path, 15-week activity heatmap,
  plain-language Marathi+English insights, chapter mastery map,
  61 achievements with optional Android notifications.
- **Daily Facts** — 10 important facts a day, auto-swiping carousel with
  share; hourly motivation line.
- **Smart search** — full-text search with filters: All / Wrong / Saved /
  Confidence / Match / Original image (Full version), plus subject filter.
- **Themes & modes** — 6 aesthetic pastel themes (Garnet, Mint, Lavender,
  Rose, Butter, Sky) applied everywhere; Light / Bistre / true Black modes.
- **Sounds** — optional, off by default, no sound on every touch; calm
  natural chimes for tab change, correct/wrong, Survival heart loss,
  flip, achievements. Haptics toggle too.
- **Tab switching preserves your place** — in-progress mission/game/
  flashcard sessions, answers and scroll restore exactly per tab.
- **Offline & private** — fully offline, no internet permission, progress
  stored only on the phone; backup export/import and reset in More.
  Only permission: optional notifications for achievements.

## Download

| Version | What you get | Size | Link |
|---|---|---|---|
| **Full** | Everything + 1,887 original question-paper images | ~50 MB | [Download Full APK](https://github.com/Mj-042/MPSC-PYQ/releases/download/v5.0.4/SahyadriQuest-full.apk) |
| **Lite** | Everything except original question images (34 image-only questions show a notice) | ~6 MB | [Download Lite APK](https://github.com/Mj-042/MPSC-PYQ/releases/download/v5.0.4/SahyadriQuest-lite.apk) |
| **Question database** | Full database as one JSON file | ~24 MB | [`database/questions.json`](database/questions.json) |

Both versions contain the **complete question database** — Lite only removes
the original paper images, nothing else.

Repository: https://github.com/Mj-042/MPSC-PYQ

Release APKs are attached to GitHub Release `v5.0.4` as
`SahyadriQuest-full.apk` and `SahyadriQuest-lite.apk`.

## Question database

- [`database/questions.json`](database/questions.json) — all 4,749 questions
  in one file: id, year, subject, topic, Marathi/English stem and options,
  answer, exam appearances, short explanations, and detailed book
  explanations (2,801 questions) under `detailedExplanation`.
- `app/assets/www/data/` — the same database as the app loads it: a light
  index, 98 lazy shards, per-subject detailed-explanation files, search
  index and the original-image manifest (`crops.js`).

Subject counts: Polity 795 · Geography 796 · History 725 · Economics 612 ·
General Science 892 · Reasoning & Maths 574 · Current Affairs 355.

## Sources and credits

Questions and explanations were compiled from official MPSC question papers
and the following published PYQ books. **The books themselves are not
included in this repository** — please buy them from the publisher/bookseller
to support the authors. Download/purchase links to be added by the maintainer
(only official publisher/store links will be listed here).

| Subject | Source book | Questions in book |
|---|---|---|
| Polity | Combine Polity PYQ | 401 |
| History (India + Maharashtra) | Combine History PYQ | 531 |
| Economics | Combine Economy PYQ | 423 |
| Geography (Maharashtra + India) | Combine Geography PYQ | 517 |
| General Science (Biology/Chemistry/Physics) | Combine Science PYQ | 529 |
| Reasoning & Maths | Separate Maths & Reasoning PYQ book (not Combine) | 504 |
| Current Affairs | Official MPSC papers (no Combine book) | — |
| All subjects | Official MPSC final answer keys (Group B/C prelims, Rajyaseva prelims) | — |

Official MPSC papers and final keys: Maharashtra Public Service Commission
(mpsc.gov.in). Where a book answer and the official final key differ, the
official key is kept and the conflict is flagged in the explanation.

## Build from source

Requirements: JDK 17 and an Android SDK with build-tools + platform
(android-34 used for releases). No Gradle needed.

```bash
export ANDROID_SDK=$HOME/Android/Sdk   # path to your SDK
./build.sh full    # dist/SahyadriQuest-full.apk  (with original images)
./build.sh lite    # dist/SahyadriQuest-lite.apk  (without original images)
```

Signing: set `KEYSTORE`, `KEY_ALIAS`, `KEYSTORE_PASSWORD`, `KEY_PASSWORD`
for a release key. Without them, a local debug keystore is generated
(gitignored — never commit a keystore).

## Repository layout

```
app/                  Android app (manifest, Java WebView shell, res)
app/assets/www/       Web UI (index.html), fonts/photos, question database shards
variants/full/crops/  1,887 original question images (Full version only)
database/             questions.json — full database export
build.sh              builds Full or Lite APK
```

## License

- **Code** (Java shell, HTML/CSS/JS UI, build script): [MIT](LICENSE).
- **Content** (questions, explanations, book text, original paper images,
  subject photos, fonts, app icon): **not** covered by MIT — see
  [CONTENT-NOTICE.md](CONTENT-NOTICE.md). Rights belong to MPSC, the book
  publishers/authors and other respective owners. This is an unofficial,
  non-commercial study aid; it is not affiliated with MPSC.
