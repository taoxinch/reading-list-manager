# Project Journal

This journal is kept in the repository and updated as work progresses. It records decisions and their rationale, task allocation, and the current status of each part of the toolchain.

> Solo project: "meetings" are recorded as personal progress notes.

---

## 2026-12-01 — Environment & repository setup

### Decisions

- **Domain**: reading-list manager (one of the three assigned domains).
- **Gradle version**: 8.14.8 (latest 8.x stable) instead of 9.9.3 — mature Kotlin-plugin compatibility and a more reproducible build. The distribution is fetched from the Tencent mirror because `services.gradle.org` is unreachable from this network (connection reset).
- **Branching model**: GitHub Flow — see [branching-model.md](branching-model.md). Rationale: keeps commit history readable as a narrative.
- **Repository visibility**: private (to be shared with the marker at submission).

### Tasks

- Solo: `taoxinch` — development, testing, documentation, and demonstration.

### Toolchain status

| Part | Status |
|---|---|
| JDK | 21.0.12.1 (LTS) — ready |
| Git | 2.45.1 + SSH — ready, authenticated to GitHub |
| Gradle | 8.14.8 installed for bootstrapping; wrapper pending |
| gh CLI | 2.106.0 installed and authenticated |
| Build / tests / static analysis | not yet configured |

---

## 2026-12-01 — Build baseline (Gradle wrapper + pinned dependencies)

### Decisions

- **Kotlin**: 2.3.21 (latest 2.x stable compatible with Gradle 8.14.8; 2.4.x targets Gradle 9).
- **JUnit**: 5.14.5 (Jupiter) — 5.x chosen over 6.x for API stability.
- **Wrapper `distributionUrl`**: pointed at the Tencent mirror so `./gradlew` works on a clean clone without a VPN.
- **Java toolchain**: pinned to 21 via `jvmToolchain(21)`.

### Issues & resolutions

- `:test` first failed with "Could not complete execution for Gradle Test Executor" — fixed by adding `testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.14.5")`.

### Toolchain status

| Part | Status |
|---|---|
| Gradle wrapper | generated (8.14.8), committed |
| Build | `./gradlew build` succeeds |
| Tests | 1 smoke test passes (JUnit 5 wired) |
| Static analysis | not yet configured |

---

## 2026-12-01 — Domain model, CLI and persistence

### Decisions

- **CLI library**: Clikt 4.4.0 (not 5.2.1) — Clikt 5 changed the option/argument API substantially; 4.4.0 is stable and well-documented.
- **Persistence**: kotlinx-serialization-json 1.13.0, storing a `ReadingList` as pretty-printed JSON.
- **Two non-trivial data structures**: `Book` (enum status, validated 1-5 rating) and `ReadingList` (duplicate detection, update, filter by status, sort, count-by-status).

### Issues & resolutions

- Clikt's `.default()` is a top-level extension function that needs an explicit import (`com.github.ajalt.clikt.parameters.options.default`).
- The runtime data file `readinglist.json` was accidentally committed with the source; caught it in `git status`, added it to `.gitignore`, and removed it from tracking.

### Toolchain status

| Part | Status |
|---|---|
| CLI | 5 sub-commands (add/list/update/remove/stats) |
| Persistence | JSON file, load/save with clear errors |
| Tests | 21 tests (domain, persistence, CLI parsing) |
| Static analysis | not yet configured |

---
