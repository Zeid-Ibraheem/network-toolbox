# Roadmap

Each step is an issue in the matching milestone. Dates are targets, not promises; the school deadline is the end of January 2027 (exact day set by the school).

## v0.1.0: school release (end of January 2027)

| Week of | Step | Done when |
|---|---|---|
| 7 Dec 2026 | Android Studio project, package layout, EN/FR strings, Home, Settings, History, Result screens (empty) | the app opens and every screen is reachable |
| 14 Dec 2026 | `HttpsClient` and `History` / `Settings` storage | a test call to RIPEstat shows up on screen and survives a restart |
| 21 Dec 2026 | IP calculator: subnet maths, splitting, RIPEstat lookups | the examples in the spec give the right answers |
| 4 Jan 2027 | Domain audit: the 6 checks and the score | tested on 5 real domains, results match a desktop `dig` |
| 11 Jan 2027 | Mobile cells: reading `CellInfo`, gauges, OpenCelliD lookups | measured at home and at the IUT, saved, shown in History |
| 18 Jan 2027 | Errors and edge cases: no network, wrong input, no key, rotation, French everywhere | nothing crashes in the checklist below |
| 25 Jan 2027 | Report (PDF), archive without keys, signed APK on GitHub, screenshots in the README | handed in |

Checklist before handing in:

- [ ] At least 3 activities, Intents between them, ConstraintLayout everywhere
- [ ] Every text in English and French
- [ ] Works with mobile data, Wi-Fi, and shows a clear message with no network
- [ ] History still there after closing the app and restarting the phone
- [ ] No key, password or personal address anywhere in the archive or the repo
- [ ] Report explains the choices (APIs, storage, permissions) and their limits

## v0.2.0: more tools (after January)

- CVE lookup (NVD)
- Speed test
- Network scanner
- Optional: share cell measurements with OpenCelliD (opt-in)
