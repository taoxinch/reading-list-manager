# Branching Model

This repository follows **GitHub Flow** — a lightweight, trunk-based model with short-lived feature branches.

## Branches

| Branch | Purpose |
|---|---|
| `main` | Always buildable and runnable; the single long-lived, releasable branch. |
| `feature/<topic>` | One short-lived branch per feature or task, branched from `main` and merged back via a pull request. |

## Rules

1. `main` is protected: no direct commits. Every change reaches `main` through a pull request.
2. Each unit of work (build setup, domain model, CLI, tests, docs) gets its own `feature/<topic>` branch, e.g. `feature/gradle-setup`, `feature/domain-model`, `feature/cli`.
3. A feature branch is merged only when it is complete and its build and tests pass.
4. Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/): `feat:`, `fix:`, `docs:`, `test:`, `refactor:`, `chore:`.
5. The feature branch is deleted after merging.

## Why GitHub Flow

- A single long-lived branch plus short-lived feature branches keeps the history readable as a narrative — one pull request per feature.
- It satisfies the requirement of multiple feature branches merged via pull request, without merge-commit noise.
- It is the default workflow of the GitHub toolchain used here.

## Planned feature branches

1. `feature/gradle-setup` — Gradle wrapper, pinned dependencies, reproducible build.
2. `feature/domain-model` — domain data structures and persistence.
3. `feature/cli` — sub-commands, argument parsing, validation, error handling.
4. `feature/tests-analysis` — unit tests, coverage, static analysis.
5. `feature/docs` — README and report.
