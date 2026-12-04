# Contributing

Short rules so two people can work on this without stepping on each other.

## Setup

1. Clone, then run `bash scripts/install-hooks.sh` once. It turns on the checks that stop secrets and personal data from being committed.
2. Open the folder in Android Studio.
3. API keys go in the app settings on your phone, never in the code.

## Work

- One issue = one branch: `feature/ip-calculator`, `fix/history-crash`, `docs/report`.
- Small commits, message in English, starting with a verb: `Add subnet splitting`, `Fix crash with empty domain`.
- Open a pull request into `main` and link the issue (`Closes #12`). The other person reads it before merging.
- Every new text goes in `strings.xml` **and** `values-fr/strings.xml` in the same commit.

## Code

- Standard Java and Android naming.
- Screens in `ui/`, logic in `tools/`, network in `network/`, storage in `storage/`. A screen never builds a URL or parses JSON.
- Network calls never on the main thread.

## Release

The version number lives in one place (`app/build.gradle`). Releases are built and signed by GitHub, never on a laptop.
