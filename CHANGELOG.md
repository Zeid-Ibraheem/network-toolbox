# Changelog

All notable changes to this project are listed here. Versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added

- Android app skeleton (Java, minSdk 24): Home, History, Result and Settings screens, English and French, per-app language choice.
- IP calculator: network, broadcast, host range and count, mask, wildcard, address type, subnet splitting, "My IP" and owner of a public address through RIPEstat, save to history.
- Shared HTTPS client and history storage.
- Unit tests for the IP maths, and a GitHub workflow that runs tests, lint and a debug build on every push.
- Project start: README, specification, repository skeleton and publication checks. No code yet.
- Docs: screens, architecture (with diagrams), APIs with real field names, week-by-week roadmap, contributing rules.
- Issue and pull request templates; labels, milestones and one issue per roadmap step on GitHub.

### Changed

- Mobile cells tool now uses OpenCelliD instead of the ANFR data, which has no query API.
