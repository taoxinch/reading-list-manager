# Demo script (10 minutes)

## 0. Repository walkthrough (1 min)

- `git log --oneline` — the history reads as a narrative: five merged pull requests, one feature each.
- Point at `docs/branching-model.md` (GitHub Flow) and `docs/project-journal.md` (decisions recorded weekly, not backfilled).

## 1. Reproducible build (2 min)

- From a clean clone: `./gradlew build`.
- Point out what it proves: the wrapper pins Gradle 8.14.8, dependencies are pinned, and tests + detekt + the Kover report all run in one command.

## 2. Tests (1 min)

- `./gradlew test` — 24 tests, 0 failures.
- Show one domain test (`ReadingListTest`) and one CLI test (`CliTest`).

## 3. Coverage (1 min)

- Open `build/reports/kover/html/index.html` — 85.5% line coverage.
- Highlight that the domain layer is ~92%+ covered, and that the uncovered remainder is mostly `main()` and error branches.

## 4. Static analysis (1 min)

- `./gradlew detekt` — 0 unresolved findings.

## 5. The application (3 min)

- `./gradlew installDist`, then run the binary:

```bash
reading-list-manager add "Clean Code" "Robert Martin" --rating 5
reading-list-manager add "The Pragmatic Programmer" "Andrew Hunt" --status reading
reading-list-manager list
reading-list-manager update "Clean Code" --status finished
reading-list-manager stats
reading-list-manager remove "Clean Code"
```

- Show the JSON file to demonstrate persistence.
- Show an error case: adding a duplicate book prints a clear message and exits non-zero.

## 6. Q&A points (1 min)

- **Why GitHub Flow?** One long-lived branch + short-lived feature branches keeps the history readable as a narrative.
- **Why Gradle 8.14.8 (not 9.x)?** Mature Kotlin-plugin compatibility and a more reproducible build.
- **Why Clikt 4.4.0 (not 5.x)?** 5.x changed the option/argument API substantially; 4.4.0 is stable and well-documented.
- **Why 85.5% and not 100%?** The remaining lines are `main()` and defensive error branches, which are not meaningful to exercise.
