# Specification

## Context

School project for SAÉ 3.02 "Developing communicating applications" (BUT R&T, 2nd year, IUT Nancy-Brabois, 2026-2027). The brief: build the prototype of an app that would be useful in our future job, in Java with Android Studio. Due at the end of January 2027.

## Required by the brief

| Requirement | How this app meets it |
|---|---|
| At least 3 screens (activities) | Home, one screen per tool, result details, history, settings |
| Data passed between screens with Intents | Home → tool, tool → result details, history → result details |
| Layouts in ConstraintLayout | Every screen |
| At least English and French | All text in `strings.xml`, with a `values-fr` copy, from day one |
| Talks to a remote service over HTTPS | RIPEstat, DNS over HTTPS, OpenCelliD (see [apis.md](apis.md)) |
| Data kept after the app is closed | Shared history and settings in `SharedPreferences` |
| Delivered without personal keys or passwords | No key in the code; optional keys are typed in the settings |

## Who it's for

A network or telecom technician on site: someone who needs a quick answer ("which range is this address in?", "is this domain's mail set up properly?", "how good is the signal here, and which antennas are around?") without opening a laptop.

## Tools

### IP calculator

- Input: an IPv4 address with a prefix (`/26`) or a mask (`255.255.255.192`).
- Computed locally: network address, broadcast address, first and last usable address, number of hosts, full mask and wildcard, private or public.
- Subnet splitting: "N subnets of at least M hosts" gives the list of ranges.
- For a public address, the RIPEstat API gives the announced prefix, the network number (AS), its holder and the registry allocation.
- A "My IP" button shows the phone's public address and its provider.

### Domain audit

- Input: a domain name.
- DNS over HTTPS (JSON API): A, AAAA, MX, TXT (SPF), `_dmarc` TXT (DMARC), DNSSEC flag.
- Certificate expiry date, read from the HTTPS connection to the site.
- Output: a score and one plain sentence for each missing or weak point.

### Mobile cells

- Read from the phone: network type, operator, cell identifier, area code, band, RSRP (received power), RSRQ and SINR (signal quality), shown with a colour gauge.
- From OpenCelliD (free key typed in the settings): estimated position and reach of the cell the phone is connected to, and the other known cells around.
- Each measurement is saved with time and place.
- Known limits: 5G in France is mostly non-standalone (anchored on 4G), so Android often reports 4G values; OpenCelliD positions are estimates built from users' measurements, so a cell can be missing or a few hundred metres off. Needs the location permission while the tool is open.
- The ANFR (French frequency agency) data was the first idea, but it only comes as a weekly ZIP with no query API. See [apis.md](apis.md).

### Later

- CVE lookup (NVD API; works without a key at a low request rate, an optional free key raises it).
- Speed test (download, upload, latency, jitter; tagged Wi-Fi or mobile).
- Network scanner (hosts that answer, common open ports). Limited on Android 10 and later, which hides other devices' MAC addresses, and useless on networks that isolate clients.

## Architecture

```
ui/        activities and layouts, one package per tool
tools/     the logic of each tool, no Android UI code
network/   one HTTPS client used by every tool (background thread, timeouts, errors)
storage/   history and settings (SharedPreferences, JSON)
```

The screens call the tools, the tools call `network/` and `storage/`. Nothing in `network/` or `storage/` knows about screens.

## Out of scope for the first version

Accounts, a server of my own, background measurements, the three "later" tools, sending measurements to OpenCelliD.
