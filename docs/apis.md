# APIs

Every remote call goes through `network/` (one HTTPS client, 10 s timeouts, errors turned into plain messages). Answers are checked before use: wrong type, missing field or unexpected status means "no result", never a crash.

Checked by hand in December 2026. Field names below come from real answers.

## RIPEstat (IP calculator)

No key. Run by the RIPE NCC, the registry for European IP addresses.

**Who owns a public address**

```
GET https://stat.ripe.net/data/prefix-overview/data.json?resource=193.50.0.1
```

Fields used:

| Field | Meaning |
|---|---|
| `status` | `"ok"` when the call worked |
| `data.announced` | `true` if the block is visible on the Internet |
| `data.resource` | the announced block, e.g. `193.48.0.0/14` |
| `data.asns[].asn`, `data.asns[].holder` | the network number and its owner, e.g. `2200`, `FR-RENATER - Renater` |
| `data.block.desc` | the allocation it belongs to |

**My public address**

```
GET https://stat.ripe.net/data/whats-my-ip/data.json
```

Field used: `data.ip`.

## Google Public DNS over HTTPS (domain audit)

No key. DNS questions sent as normal HTTPS requests, answers in JSON.

```
GET https://dns.google/resolve?name=_dmarc.example.com&type=TXT
```

| Field | Meaning |
|---|---|
| `Status` | `0` = found, `3` = the name doesn't exist |
| `AD` | `true` if the answer is signed and checked (DNSSEC) |
| `Answer[].type` | 1 = A, 28 = AAAA, 15 = MX, 16 = TXT |
| `Answer[].data` | the record itself |

Questions asked for one domain: `A`, `AAAA`, `MX`, `TXT` (looking for `v=spf1`), `TXT` on `_dmarc.<domain>` (looking for `v=DMARC1` and its `p=` policy). The certificate expiry date is read from the HTTPS connection to the site itself, no API needed.

Fallback if Google is unreachable: Cloudflare (`https://cloudflare-dns.com/dns-query`, header `accept: application/dns-json`), same answer format.

## OpenCelliD (mobile cells)

Free key, typed in the settings. The largest open database of cell locations, filled by its users.

**Where is the cell I'm connected to**

```
GET https://opencellid.org/cell/get?key=KEY&mcc=208&mnc=1&lac=TAC&cellid=CI&radio=LTE&format=json
```

`mcc` (country, 208 = France), `mnc` (operator), `lac` (area code, called TAC in 4G) and `cellid` come from Android's `CellInfo`. Answer: `lat`, `lon`, `range` (estimated reach in metres), `samples` (how many measurements back it).

**Cells around me**

```
GET https://opencellid.org/cell/getInArea?key=KEY&BBOX=latmin,lonmin,latmax,lonmax&format=json&limit=50
```

Answer: `count` and a `cells` list with the same fields. 50 cells at most per call.

Limits and conditions:

- A free key allows 1000 requests a day. Error 7 / HTTP 429 means the daily limit is reached, error 6 / HTTP 503 means too many calls too fast.
- OpenCelliD says these calls are free for apps that also send measurements back. The app will offer that as an opt-in setting (off by default, the user's position leaves the phone only if they switch it on).
- To confirm on the first real call: the base address (`opencellid.org`) and that a new free key is accepted for both calls.

Why not the ANFR (the French frequency agency) data: it is open and very complete, but published only as a weekly ZIP of about 20 MB, with no query API. Using it would mean downloading and indexing that file on the phone. Kept as an idea for later.

## NVD (CVE lookup, later)

Key optional. Run by NIST, the US standards agency.

```
GET https://services.nvd.nist.gov/rest/json/cves/2.0?keywordSearch=Cisco%20IOS%20XE&resultsPerPage=20
```

| Field | Meaning |
|---|---|
| `totalResults` | how many flaws match |
| `vulnerabilities[].cve.id` | e.g. `CVE-2009-1168` |
| `vulnerabilities[].cve.published` | date |
| `vulnerabilities[].cve.descriptions[]` | text, keep `lang = "en"` |
| `vulnerabilities[].cve.metrics` | severity score; old flaws only have `cvssMetricV2`, newer ones `cvssMetricV31`, the app reads whichever is there |

Without a key the NVD accepts about 5 requests per 30 seconds; a free key raises that.
