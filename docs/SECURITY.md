# Security

## Level

This repository is public, so it follows level 2 of my common rules: the level 1 basics, plus checks that block personal data before it can be published, plus a signed APK once there is a release.

The app talks only to public HTTPS APIs. It does not accept incoming connections and does not control any machine.

## What never goes in this repository

- API keys, tokens, passwords, signing keys
- IP addresses, machine names, MAC addresses, account names or paths from my own setup

Optional API keys are typed in the app settings and stay on the phone.

## Checks

- Git hooks (`.githooks/`, enabled by `scripts/install-hooks.sh`) scan every commit and push for secrets (gitleaks) and for the words in a personal blocklist kept outside the repo.
- `.github/workflows/public-safety.yml` runs the same scan on GitHub for the whole history.

## Data handled by the app

- Results history and settings, stored only on the phone.
- The phone's position, only while the mobile cells tool is open. It is sent only to OpenCelliD, as the search area for nearby cells, and as measurements only if the user turns that option on (off by default).
- API keys, stored in the app's private settings on the phone.

## Reporting a problem

Open an issue on GitHub. Don't paste keys or personal data in it.
