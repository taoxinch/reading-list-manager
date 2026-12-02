# Reading List Manager

A Kotlin command-line application for managing a personal reading list.

> **Assignment 1 (CA1)** — individual major assignment: a Kotlin CLI application delivered through a professional toolchain.

## Purpose

`reading-list-manager` keeps a persistent reading list from the command line. It stores each book with a reading status (`want to read` / `reading` / `finished`), an optional 1–5 star rating and a personal note, and supports the everyday operations of a reader: add, list (with filter and sort), update, remove, and summary statistics.

The application is deliberately small. The point of the assignment is the **toolchain around it** — a real Git workflow, a reproducible Gradle build, tests, coverage and static analysis — not the business logic itself.

## Build and run

**Prerequisite**: JDK 21. Gradle and all dependencies are pinned and fetched automatically by the wrapper.

```bash
./gradlew build          # compile + run tests + detekt + generate the Kover coverage report
./gradlew run --args="stats"
```

To install and run a distribution:

```bash
./gradlew installDist
./build/install/reading-list-manager/bin/reading-list-manager add "Clean Code" "Robert Martin" --rating 5
```

### Sub-commands

| Command | Purpose |
|---|---|
| `add <title> <author> [--status …] [--rating 1-5] [--note …]` | add a book |
| `list [--status …] [--sort title\|author]` | list books |
| `update <title> [--status …] [--rating …] [--note …]` | update a book |
| `remove <title>` | remove a book |
| `stats` | count books by status |

Data is persisted as JSON (default `readinglist.json`; override with `--file`). Invalid input and domain errors (duplicate book, unknown book) produce a clear message and a non-zero exit code.

## Architecture

Three layers, one package each:

```
src/main/kotlin/com/taoxinch/readinglist/
├── domain/        Book, ReadingStatus, ReadingList  — the model and its operations
├── persistence/   ReadingListStore                  — JSON load/save (kotlinx-serialization)
└── Main.kt        Clikt CLI                         — sub-commands, parsing, validation, error handling
```

- **domain** — `Book` (a validated data class) and `ReadingList` (the two non-trivial data structures: duplicate detection, update, filter by status, sort, count-by-status).
- **persistence** — `ReadingListStore` reads and writes the list as pretty-printed JSON; a missing file loads as empty and a corrupt file fails with a clear error.
- **cli** — Clikt sub-commands parse and validate arguments, then translate domain exceptions into friendly CLI errors.

The CLI depends on the domain, but the domain knows nothing about the CLI. Only the persistence layer touches the filesystem.

## Test and analysis results

- **Tests** — 24 tests, 0 failures (JUnit 5). Domain logic, persistence round-trip and command-line parsing/execution are all exercised.
- **Coverage** — 85.5% line coverage (Kover). `koverHtmlReport` is wired into `check`, so `./gradlew build` produces the report at `build/reports/kover/html/`.
- **Static analysis** — detekt with 0 unresolved findings.

## How the toolchain changed how I work

- **Git + pull requests** forced the work into small, reviewable units — one feature branch per change — and made the history readable as a narrative. Reviewing `git status` before committing also caught a runtime data file that should never have been tracked.
- **The Gradle wrapper** made the build reproducible: a clean clone builds identically, and pinned versions remove "works on my machine" as an excuse.
- **Tests** turned each feature into something I could change without fear. They exposed a missing JUnit Platform launcher immediately, long before it could surface in a demo.
- **detekt** caught real issues I would have shipped otherwise — swallowed exceptions, over-broad catches, magic numbers — and enforced a consistent baseline.
- **Kover** made the untested paths visible. It is easy to *feel* tested while whole branches are never run; the numbers forced me to close those gaps (coverage rose from ~70% to 85.5%).

## References

- [Kotlin](https://kotlinlang.org/docs/home.html)
- [Gradle](https://docs.gradle.org/current/userguide/userguide.html)
- [Clikt](https://ajalt.github.io/clikt/)
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
- [JUnit 5](https://junit.org/junit5/docs/current/user-guide/)
- [Kover](https://github.com/Kotlin/kotlinx-kover)
- [detekt](https://detekt.dev/)

## Repository

- [Branching model](docs/branching-model.md)
- [Project journal](docs/project-journal.md)
