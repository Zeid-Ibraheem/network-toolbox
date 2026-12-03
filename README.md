# Network Toolbox

A pocket toolbox for network and telecom techs, on Android.

I'm building it in Java for my second-year networks & telecom degree (BUT R&T, IUT Nancy-Brabois). The idea is simple: the checks I keep doing on a laptop in lab sessions, I want them in my pocket, with a history of every result.

> **Status: just started.** There is no code yet, only the plan. First release planned for the end of January 2027.

## What it will do

**First version (January 2027)**

| Tool | What you give it | What you get |
|---|---|---|
| **IP calculator** | an address like `192.168.10.37/26` | network and broadcast addresses, usable range, host count, subnet splitting. For a public IP: who owns it, its AS number and country (RIPEstat). |
| **Domain audit** | a domain like `example.com` | its IPv4/IPv6 addresses, mail servers, SPF, DMARC and DNSSEC status, certificate expiry, with a plain-English line for each missing point. |
| **4G/5G cells** | nothing, it reads your phone | network type, operator, signal strength and quality, and the antenna sites declared around you (ANFR open data). Every measurement is saved with time and place. |

**Later**

- **Known flaws (CVE)**: type a device model, get its known vulnerabilities from the NVD, and see new ones since your last visit.
- **Speed test**: download and upload speed, latency and jitter, tagged Wi-Fi or mobile.
- **Network scanner**: who answers on the local network and which common ports are open.

Every tool writes to one shared history, so you can compare results over time or between places.

## How it's built

- Java, Android Studio, Android 7.0 and up (minSdk 24)
- Network calls with `HttpURLConnection` on a background thread, JSON with `org.json`
- Local storage with `SharedPreferences`
- English and French interface
- One package per tool, plus a shared network layer and a shared storage layer, so adding a tool doesn't touch the others

No account, no tracking, no server of mine: the app only talks to the public APIs listed above. API keys, if a tool ever needs one, are typed in the app settings and never stored in this repo.

More detail in [docs/specification.md](docs/specification.md).

## Roadmap

- [ ] App skeleton: home screen, settings, shared history, EN/FR
- [ ] IP calculator
- [ ] Domain audit
- [ ] 4G/5G cells
- [ ] First signed release
- [ ] CVE lookup, speed test, network scanner

## License

MIT, see [LICENSE](LICENSE).
