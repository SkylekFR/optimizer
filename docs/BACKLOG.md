# Backlog

Status: `done`, `ready` (can start now), `blocked` (needs another story), `later`.
Source of truth for the product: the "MVP scope", "Task catalogue" and "Scoring rules" pages shared by the product owner.

## Wave 1: domain (pure Kotlin, in `shared/commonMain`)

**US-00 Round 1 swipe use cases** — `done`
As a user I answer "is this yours?" card by card, and can undo.

**US-01 Task catalogue data** — `ready`
As a user I see 28 everyday task cards, so I recognise my own life.
- 28 `TaskCard`s in 7 categories (cleaning 6, meals 4, laundry 4, shopping 4, admin 6, invisible 3, health 1), with default minutes, frequency and mental load (light, medium, heavy).
- Texts are keys, not French strings. A `TaskCatalogue` implementation serves them in the catalogue order.
- Test: count per category, no duplicate ids, every card has positive minutes and frequency.

**US-02 Suggestion scoring** — `ready`
As a user I get the best ideas first: most time won for least effort.
- Lever table from the scoring rules (stop, reduce, shorter but more often, do differently, group, automate, equip, share at home, delegate), with saving share, effort 1 to 3 and cost.
- Score = hours saved per month divided by effort. Order: get-off-plate cards first, then highest score, ties by heaviest mental load.
- Guards: never "stop" for health cards; hide paid levers when the user has no money; "share at home" only for shared homes; one lever per card.
- Per-card exceptions from the scoring rules page.
- Test with the three worked examples (dishwasher, batch cooking, bills) and each guard.

## Wave 2: rest of the domain

**US-03 Custom tasks** — `blocked` by US-01. Add your own task; name stays on the phone, only the count may be recorded.
**US-04 Round 2 (keep or drop) and estimate edits** — `blocked` by US-01. Slider range 5 to 120 minutes, frequency, mental load; undo.
**US-05 Results** — `blocked` by US-04. Hours per week, mental load, top 3 to drop. Always labelled as estimates.
**US-06 Goal and suggestions list** — `blocked` by US-02, US-05. Weekly goal (2 h, 5 h, as much as possible), money yes or no; accept or skip; potential-time counter; say so when the goal cannot be reached.
**US-07 Check-in** — `blocked` by US-06. Per action done, partly or not done; time really saved; reported time kept apart from the estimate.

## Wave 3: data and platform

**US-08 Local persistence (SQLDelight)** — `blocked` by US-04. Implements the stores behind the existing interfaces.
**US-09 Anonymous events and feedback (Ktor client)** — `blocked`. Off by default, consent text, no names or free text; client behind an interface with a fake.

## Wave 4: screens

**US-10 Android: home and "how it works"** — `blocked`. Compose; energy bar charged by scrolling; effects with reduce-motion respected and under 3 flashes per second.
**US-11 Android: round 1 swipe** — `blocked` by US-00, US-01.
**US-12 iOS shell and first screens in SwiftUI** — `later`. Needs a Mac.
