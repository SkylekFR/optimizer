# Backlog

Status: `done`, `in progress`, `ready` (can start now), `blocked` (needs another story), `later`.
Source of truth for the product: the "MVP scope", "Task catalogue" and "Scoring rules" pages shared by the product owner.

## Epics

| Epic | Goal for the user | Stories | Wave |
|---|---|---|---|
| E1 Capture | "Show me what I do": swipe through everyday tasks, add my own | US-00, US-01, US-03 | 1 |
| E2 Decide | "Keep it or get it off my plate", with editable estimates | US-04 | 2 |
| E3 Results | "Here is where my time goes" | US-05 | 2 |
| E4 Optimise | "Here is how to win time back", best ideas first | US-02, US-06 | 1 to 2 |
| E5 Follow-up | "Did it work?" check-in, and a private share image | US-07, US-13 | 2 |
| E6 Platform | Local data, anonymous events and feedback, privacy | US-08, US-09 | 3 |
| E7 Android app | Compose screens on top of the shared domain | US-10, US-11, US-14 | 4 |
| E8 iOS app | SwiftUI screens on top of the same domain | US-12 | later |
| E9 Delivery | Build, CI, quality gates | US-15 | 1 |

## E1 Capture

**US-00 Round 1 swipe use cases** — `done`
As a user I answer "is this yours?" card by card, and can undo.

**US-01 Task catalogue data** — `done` (merged, not compiled yet)
As a user I see 28 everyday task cards, so I recognise my own life.
- 28 `TaskCard`s in 7 categories (cleaning 6, meals 4, laundry 4, shopping 4, admin 6, invisible 3, health 1), with default minutes, frequency and mental load (light, medium, heavy).
- Texts are keys, not French strings. A `TaskCatalogue` implementation serves them in the catalogue order.
- Test: count per category, no duplicate ids, every card has positive minutes and frequency.

**US-03 Custom tasks** — `ready`
As a user I add a task that is not in the list. The name stays on the phone; only the count may be recorded.

## E2 Decide

**US-04 Round 2 (keep or drop) and estimate edits** — `ready`
As a user I decide for each of my tasks, and correct the estimate (slider 5 to 120 minutes, frequency, mental load), with undo.

## E3 Results

**US-05 Results** — `blocked` by US-04
As a user I see hours per week, mental load and my top 3 tasks to drop. Always labelled as estimates.

## E4 Optimise

**US-02 Suggestion scoring** — `done` (merged, not compiled yet)
As a user I get the best ideas first: most time won for least effort.
- Lever table from the scoring rules (stop, reduce, shorter but more often, do differently, group, automate, equip, share at home, delegate), with saving share, effort 1 to 3 and cost.
- Score = hours saved per month divided by effort. Order: get-off-plate cards first, then highest score, ties by heaviest mental load.
- Guards: never "stop" for health cards; hide paid levers when the user has no money; "share at home" only for shared homes; one lever per card.
- Per-card exceptions from the scoring rules page.
- Test with the three worked examples (dishwasher, batch cooking, bills) and each guard.

**US-06 Goal and suggestions list** — `blocked` by US-02, US-05
As a user I set a weekly goal (2 h, 5 h, as much as possible) and whether I can spend money, then accept or skip ideas while a potential-time counter fills. If the goal cannot be reached, the app says so.
- Glue to write: `TaskCard` stores occurrences per month and no levers, while `ScoringInput` wants occurrences per year and the levers each card offers. Add the "possible levers" per card from the catalogue page and a mapper.
- Open product question: the scoring page's "pay bills, automate" example gives score 0.1 (effort 2) but its exceptions table says effort 1 (score 0.2). Decide which is right.

## E5 Follow-up

**US-07 Check-in** — `blocked` by US-06
As a user, two weeks later, I say per action done, partly or not done, and the time really saved. Reported time stays apart from the estimate.

**US-13 Share image data** — `blocked` by US-06
As a user I can share one big number of potential hours per week. Nothing is sent unless I tap.

## E6 Platform

**US-08 Local persistence (SQLDelight)** — `blocked` by US-04
Implements the stores behind the existing interfaces. Data stays on the phone.

**US-09 Anonymous events and feedback (Ktor client)** — `blocked`
Off by default, with consent text, no names or free text. The client sits behind an interface with a fake. No server exists yet, so this story starts with the interface and a local queue.

## E7 Android app

**US-10 Home and "how it works"** — `blocked` by US-15
Compose. Energy bar charged by scrolling; "Passer" link; effects respect reduce-motion and stay under 3 flashes per second.

**US-11 Round 1 swipe screen** — `blocked` by US-00, US-01, US-15

**US-14 Android shell** — `blocked` by US-15
App module, theme (dark, lime accent), navigation, neutral application id.

## E8 iOS app

**US-12 SwiftUI shell and first screens** — `later`. Needs a Mac.

## E9 Delivery

**US-15 Gradle setup and CI** — `ready`
As the team I can build and test on every push.
- Gradle wrapper, version catalogue with real versions, `shared` module configured for Android (iOS targets behind a flag).
- GitHub Actions workflow running `./gradlew :shared:allTests` on push and pull request.
- Note: agents cannot test this locally; the workflow is the verification.
