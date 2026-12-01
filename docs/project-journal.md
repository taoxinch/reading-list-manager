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
