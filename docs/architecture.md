# Architecture

## Layers

```mermaid
flowchart TD
    UI["ui/ — activities and layouts<br/>(one package per tool)"]
    TOOLS["tools/ — the logic of each tool<br/>(no Android UI code)"]
    NET["network/ — one HTTPS client<br/>(background thread, timeouts, errors)"]
    STORE["storage/ — history and settings<br/>(SharedPreferences, JSON)"]
    APIS[("Public APIs<br/>RIPEstat, DNS over HTTPS,<br/>OpenCelliD, NVD")]

    UI --> TOOLS
    TOOLS --> NET
    TOOLS --> STORE
    NET --> APIS
```

Rules:

- Arrows only go down. `network/` and `storage/` never know about screens.
- A tool can be tested without a phone screen: give it an input, check the result.
- Adding a tool means one new package in `ui/` and one in `tools/`. Nothing else changes.

## Packages

```
app/src/main/java/<package>/
├── ui/
│   ├── HomeActivity            list of tools
│   ├── HistoryActivity         all saved results
│   ├── ResultActivity          one result in detail (shared by every tool)
│   ├── SettingsActivity        API keys, language, opt-ins
│   ├── ip/IpActivity
│   ├── domain/DomainActivity
│   └── cells/CellsActivity
├── tools/
│   ├── ip/                     subnet maths + RIPEstat lookups
│   ├── domain/                 DNS checks + certificate expiry
│   └── cells/                  reading CellInfo + OpenCelliD lookups
├── network/
│   └── HttpsClient             GET, JSON, errors
└── storage/
    ├── History                 add, list, delete results
    └── Settings                keys and options
```

The Java package name is set once in `app/build.gradle` (`namespace`), when the Android Studio project is created.

## How a request travels

```mermaid
sequenceDiagram
    participant S as Screen (main thread)
    participant T as Tool
    participant N as HttpsClient (background thread)
    participant A as API
    participant H as History

    S->>T: run(input)
    T->>N: get(url)
    N->>A: HTTPS GET
    A-->>N: JSON
    N-->>T: parsed answer, or an error
    T->>H: save result
    T-->>S: result (back on the main thread)
    S->>S: show it, or show the error message
```

Android refuses network calls on the main thread (`NetworkOnMainThreadException`), so `HttpsClient` runs them on an `ExecutorService` and the result comes back with `runOnUiThread`.

## Screen flow

```mermaid
flowchart LR
    Home --> Ip[IP calculator]
    Home --> Domain[Domain audit]
    Home --> Cells[Mobile cells]
    Home --> History
    Home --> Settings
    Ip --> Result
    Domain --> Result
    Cells --> Result
    History --> Result
```

Every arrow is an `Intent`. Going to `Result` carries the id of the saved result, never the whole result: the screen reads it from `History`, so it also works after the app was closed.

## Saved data

One JSON list in `SharedPreferences`, one entry per result:

```json
{
  "id": "unique id",
  "tool": "ip | domain | cells",
  "time": "2027-01-10T14:32:00Z",
  "input": "what the user typed or measured",
  "result": { "tool-specific fields": "..." }
}
```

Written after every new result, read when a screen opens. If it ever gets too big for `SharedPreferences`, the switch to a database (Room) stays inside `storage/`.
