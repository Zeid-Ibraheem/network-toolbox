# Network Toolbox

A pocket toolbox for network and telecom techs, on Android.

I'm building it in Java for my second-year networks & telecom degree (BUT R&T, IUT Nancy-Brabois). The idea is simple: the checks I keep doing on a laptop in lab sessions, I want them in my pocket, with a history of every result.

> **Status: early code.** The app skeleton and the IP calculator are in; the other tools are still empty screens. Not released yet: first release planned for the end of January 2027. Progress is tracked in the [issues](../../issues) and [milestones](../../milestones).

## What it will do

**First version (January 2027)**

| Tool | What you give it | What you get |
|---|---|---|
| **IP calculator** | an address like `192.168.10.37/26` | network and broadcast addresses, usable range, host count, subnet splitting. For a public IP: who announces it, its network number (AS) and block. |
| **Domain audit** | a domain like `example.com` | its IPv4/IPv6 addresses, mail servers, SPF, DMARC and DNSSEC status, certificate expiry, with a plain-English line for each missing point. |
| **Mobile cells** | nothing, it reads your phone | network type, operator, signal strength and quality, where the cell you're connected to is, and the other cells around you. Every measurement is saved with time and place. |

**Later**

- **Known flaws (CVE)**: type a device model, get its known vulnerabilities, and see new ones since your last visit.
- **Speed test**: download and upload speed, latency and jitter, tagged Wi-Fi or mobile.
- **Network scanner**: who answers on the local network and which common ports are open.

Every tool writes to one shared history, so you can compare results over time or between places.

## Where the data comes from

All public HTTPS APIs, no server of mine:

| Tool | Service | Key |
|---|---|---|
| IP calculator | [RIPEstat](https://stat.ripe.net/docs/data-api) | none |
| Domain audit | [Google Public DNS over HTTPS](https://developers.google.com/speed/public-dns/docs/doh/json) | none |
| Mobile cells | [OpenCelliD](https://wiki.opencellid.org/wiki/API) | free, typed in the app settings |
| CVE lookup | [NVD](https://nvd.nist.gov/developers/vulnerabilities) | optional |

Details, example answers and limits: [docs/apis.md](docs/apis.md).

## How it's built

- Java, Android Studio, Android 7.0 and up (minSdk 24)
- Network calls with `HttpURLConnection` on a background thread, JSON with `org.json`
- Local storage with `SharedPreferences`
- English and French interface
- One package per tool, plus a shared network layer and a shared storage layer, so adding a tool doesn't touch the others

No account, no tracking. API keys are typed in the app settings and never stored in this repo.

## Build it yourself

You need JDK 17 or newer and the Android SDK (Android Studio installs both).

```
git clone https://github.com/Zeid-Ibraheem/network-toolbox.git
cd network-toolbox
./gradlew testDebugUnitTest assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`. Or open the folder in Android Studio and press Run.

## Docs

- [Specification](docs/specification.md): what the app must do and how it meets the school brief
- [Screens](docs/screens.md): every screen and how you move between them
- [Architecture](docs/architecture.md): layers, packages, how a request travels
- [APIs](docs/apis.md): each service, what we ask, what comes back
- [Roadmap](docs/roadmap.md): week by week until the first release
- [Security](docs/SECURITY.md) and [Contributing](CONTRIBUTING.md)

## License

MIT, see [LICENSE](LICENSE).
