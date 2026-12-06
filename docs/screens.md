# Screens

Look: dark, plain, colour only where it means something (green = good, orange = to check, red = problem). Every layout in `ConstraintLayout`, every text in `strings.xml` (English) and `values-fr/strings.xml` (French).

Screenshots will replace these descriptions as screens get built.

## Home

- App name, then one large button per tool: **IP calculator**, **Domain audit**, **Mobile cells**.
- Below: **History** and **Settings**.
- Tools that need something missing (no key, no permission) still open, and explain what's needed.

## IP calculator

- One field: address with `/prefix` or with a mask. Wrong input is flagged under the field as you type.
- Results right below: network, broadcast, first and last host, number of hosts, mask, wildcard, private or public.
- **Split** button: "how many subnets?" and "at least how many hosts each?", then the list of ranges.
- For a public address, **Owner** button: announced block, network number (AS), holder, registry allocation (RIPEstat).
- **My IP** button: fills the field with the phone's public address.
- Every calculation can be saved to the history.

## Domain audit

- One field: domain name.
- A list of checks, each with a coloured mark and one sentence:
  - addresses (IPv4, IPv6)
  - mail servers (MX)
  - SPF: who may send mail for this domain
  - DMARC: what happens to fake mail (`none`, `quarantine`, `reject`)
  - DNSSEC: are the answers signed
  - certificate: days left before it expires
- A score out of 6 at the top. Tapping a check shows the raw record.

## Mobile cells

- Asks for the location permission the first time, and says why (Android needs it to read cell information).
- **Now**: network type (4G, 5G), operator, cell id, band, RSRP (received power), RSRQ and SINR (signal quality), each with a colour gauge.
- **Where**: estimated position of the current cell and its distance (OpenCelliD), number of cells around.
- **Save** button: stores the measurement with time and place.
- Without an OpenCelliD key: the "Now" part still works, the "Where" part points to Settings.

## Result

- Shared by every tool. Shows one saved result in full: tool, date, input, every value.
- **Share** (as text) and **Delete**.

## History

- Every saved result, newest first, with the tool's icon, the input and the date.
- Filter by tool. Long press to delete.
- Tap opens **Result**.

## Settings

- OpenCelliD key (with a link to get one), NVD key (optional, later).
- Opt-in: share my cell measurements with OpenCelliD (off by default).
- Language: system, English, French.
- **Clear history**, with a confirmation.
