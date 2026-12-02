# Assignment 1 Report — Reading List Manager

**Author:** Tao Xincheng (202583930019)
**Repository:** https://github.com/taoxinch/reading-list-manager
**Evaluated tag:** v1.0.0

## 1. Overview

This report accompanies `reading-list-manager`, a Kotlin command-line application delivered for Assignment 1 (CA1). The assignment is deliberately about the **toolchain** — a real Git workflow, a reproducible Gradle build, tests, coverage and static analysis — wrapped around a "small but non-trivial" domain.

The application manages a personal reading list. Each book has a title, author, a reading status (`want to read`, `reading`, `finished`), an optional 1–5 star rating and a note. The CLI offers `add`, `list`, `update`, `remove` and `stats` sub-commands and persists the list as JSON.

## 2. Architecture

Three layers, one package each:

```
src/main/kotlin/com/taoxinch/readinglist/
├── domain/        Book, ReadingStatus, ReadingList
├── persistence/   ReadingListStore
└── Main.kt        Clikt CLI (sub-commands, parsing, validation, error handling)
```

- **domain** — `Book` is a validated data class; `ReadingList` provides the two non-trivial data structures required: duplicate detection, update, filter by status, sort, and count-by-status.
- **persistence** — `ReadingListStore` reads/writes pretty-printed JSON with kotlinx-serialization. A missing file loads as empty; a corrupt file fails with a clear message.
- **cli** — Clikt sub-commands parse and validate arguments, then translate domain exceptions (`DuplicateBookException`, `BookNotFoundException`) into friendly CLI errors with a non-zero exit code.

The CLI depends on the domain; the domain knows nothing about the CLI. Only the persistence layer touches the filesystem.

## 3. Toolchain and decisions

| Part | Choice | Why |
|---|---|---|
| Language | Kotlin 2.3.21 | Required; latest 2.x compatible with Gradle 8.14.8 (2.4.x targets Gradle 9). |
| Build | Gradle 8.14.8 (wrapper) | Wrapper + pinned versions make the build reproducible. 8.14.8 chosen over 9.x for mature plugin compatibility. |
| CLI | Clikt 4.4.0 | Sub-commands + argument parsing with less boilerplate than hand-rolled parsing. 4.4.0 chosen over 5.x because 5.x changed the option/argument API substantially. |
| Persistence | kotlinx-serialization 1.13.0 | First-party Kotlin JSON, compile-time safe. |
| Tests | JUnit 5.14.5 | Standard JVM test framework. |
| Coverage | Kover 0.9.11 | Kotlin-native coverage (handles Kotlin better than JaCoCo); `koverHtmlReport` is wired into `check`. |
| Static analysis | detekt 1.23.8 | Standard Kotlin static analysis, default ruleset. |

**Branching model.** The repository follows GitHub Flow: a single `main` branch plus short-lived `feature/*` branches merged through pull requests. Five feature branches were merged over the course of the project (`feature/gradle-setup`, `feature/domain-model`, `feature/tests-analysis`, `feature/docs`, plus a `feature/ignore-data-file` cleanup). This keeps the commit history readable as a work narrative rather than a single final commit.

**Network decision.** `services.gradle.org` is unreachable from this network, so the Gradle wrapper's `distributionUrl` points at the Tencent mirror. This keeps `./gradlew build` working on a clean clone without extra configuration.

## 4. Results

- **Build** — `./gradlew build` succeeds on a clean clone: it compiles, runs 24 tests, runs detekt, and produces the Kover coverage report.
- **Tests** — 24 tests, 0 failures. Domain logic (Book validation, ReadingList operations), persistence round-trip, and command-line parsing/execution are all exercised.
- **Coverage** — 85.5% line coverage. The report is at `build/reports/kover/html/`.
- **Static analysis** — detekt with 0 unresolved findings.

## 5. Issues encountered and resolved

These are recorded in the project journal as they happened.

1. **Missing JUnit Platform launcher.** `:test` initially failed with *"Could not complete execution for Gradle Test Executor"*. Fixed by pinning `junit-platform-launcher:1.14.5` as a test-runtime dependency.
2. **Clikt `.default()` is an extension function.** It needs an explicit import (`com.github.ajalt.clikt.parameters.options.default`); the compiler error made this clear.
3. **Clikt's `parse()` runs the command**, it does not only parse. The first CLI tests assumed parsing was side-effect-free; they were rewritten to drive each command through its full lifecycle (parse → run → persist) against a `@TempDir` file.
4. **A runtime data file was committed by mistake.** `readinglist.json` (the CLI's default data file) slipped into a commit; `git status` review caught it, it was added to `.gitignore` and removed from tracking.
5. **Eight detekt findings** were fixed (swallowed exceptions now chain the cause, over-broad catches narrowed to `IOException`/`SerializationException`, a magic number named, a manual throw replaced with `require()`).

## 6. Reflection — how the toolchain changed how I work

- **Git + pull requests** broke the work into small, reviewable units and made the history a narrative. Reviewing `git status` before each commit caught a data file that should never have been tracked.
- **The Gradle wrapper** made the build reproducible; "works on my machine" stopped being an excuse because a clean clone builds identically.
- **Tests** gave the confidence to refactor and caught the missing launcher in seconds instead of during a demo.
- **detekt** caught real defects — swallowed exceptions, over-broad catches, magic numbers — that I would otherwise have shipped.
- **Kover** exposed untested paths: it is easy to *feel* tested while whole branches are never run, and the numbers forced me to close those gaps (coverage rose from ~70% to 85.5%).

The overall lesson is that the toolchain is not overhead: it is a safety net that turns "it works for me right now" into "it demonstrably works, and I can prove why".

## 7. References

- [Kotlin documentation](https://kotlinlang.org/docs/home.html)
- [Gradle User Manual](https://docs.gradle.org/current/userguide/userguide.html)
- [Clikt](https://ajalt.github.io/clikt/)
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Kover](https://github.com/Kotlin/kotlinx-kover)
- [detekt](https://detekt.dev/)
