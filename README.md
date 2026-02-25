# Statecharts Visualizer

A standalone visualization server for [com.fulcrologic/statecharts](https://github.com/fulcrologic/statecharts). Renders
interactive statechart diagrams in the browser, with simulation and live session monitoring.

## Quick Start

The visualizer is designed to run **from your project directory** so your chart namespaces are already on the classpath.
Add it as an inline dependency:

```bash
clj -Sdeps '{:deps {com.fulcrologic/statecharts-visualizer {:mvn/version "1.0.0"}}}' \
  -M -m com.fulcrologic.statecharts.visualizer.standalone \
  --namespaces my.app.charts
```

Then open http://localhost:8080 in your browser.

## Installation

Add the visualizer as a dev alias in your project's `deps.edn`:

```clojure
{:aliases
 {:viz {:extra-deps {com.fulcrologic/statecharts-visualizer {:mvn/version "1.0.0"}}
        :main-opts  ["-m" "com.fulcrologic.statecharts.visualizer.standalone"
                     "--namespaces" "my.app.charts,my.app.other-charts"]}}}
```

Then start it with:

```bash
clj -M:viz
```

## Three Operating Modes

### Mode 1: Namespace Scanning

Scans Clojure namespaces for public vars that contain statechart definitions (maps with `::sc/elements-by-id`). Your
namespaces must be on the classpath.

```bash
clj -M -m com.fulcrologic.statecharts.visualizer.standalone \
  --namespaces my.app.charts,my.app.other-charts
```

This is the primary mode for exploring charts during development.

### Mode 2: Remote Proxy

Proxies all Pathom queries to an existing Fulcro/Pathom server that already has statechart resolvers wired in. The viz
UI runs locally but data comes from your running app.

```bash
clj -M -m com.fulcrologic.statecharts.visualizer.standalone \
  --remote http://localhost:3000/api
```

Use this when your app is already running and you want to inspect live sessions.

### Mode 3: POST API

Starts an empty server that accepts chart definitions pushed over HTTP. Useful for babashka scripts and other external
tooling.

```bash
clj -M -m com.fulcrologic.statecharts.visualizer.standalone
```

Then push charts via POST:

```bash
curl -X POST http://localhost:8080/api/chart \
  -H "Content-Type: application/edn" \
  -d '{:key :my-chart :definition {... chart EDN ...}}'
```

Charts registered via POST support diagram rendering only (no simulation), since functions cannot be serialized over
HTTP.

## CLI Reference

| Flag              | Default | Description                                              |
|-------------------|---------|----------------------------------------------------------|
| `--port PORT`     | 8080    | HTTP server port                                         |
| `--namespaces NS` | —       | Comma-separated namespace symbols to scan for chart vars |
| `--remote URL`    | —       | URL of existing Pathom API to proxy to                   |
| `--help`          | —       | Print usage and exit                                     |

`--namespaces` and `--remote` are mutually exclusive. If neither is given, the server starts in POST-only mode.

## Features

### Interactive Simulation

Select any chart and step through it interactively in the browser:

- Toggle guard conditions on/off to explore different paths
- Send events and watch state transitions animate in real time
- Reset to initial configuration at any time

The simulator uses a custom execution model where guards are toggleable booleans and other executable content (scripts,
assigns) is a no-op.

### Live Session Monitoring

In remote proxy mode, connect to a running session by ID to:

- View the current active state configuration
- Send events to the live session
- Watch state changes as they happen

### Diagram Labels

Charts can include UML-style labels for richer diagrams:

```clojure
(require '[com.fulcrologic.statecharts.elements :refer [state transition script on-entry]])

(state {:id :processing}
  (on-entry {}
    (script {:expr some-fn :diagram/label "validate input"}))
  (transition {:event :done :target :complete
               :cond  guard-fn
               :diagram/condition "input valid?"}))
```

- `:diagram/label` on `script` elements displays as entry/exit activities
- `:diagram/condition` on transitions displays as guard labels

## Architecture

The visualizer is a thin server layer on top of resolvers that ship with the main `com.fulcrologic/statecharts` library:

```
statecharts-visualizer (this artifact)
├── standalone.clj    — CLI entry point
├── server.clj        — Ring/Jetty HTTP server
├── pathom.clj        — Pathom parser setup
└── proxy.clj         — Remote Pathom proxy

com.fulcrologic/statecharts (dependency)
├── visualization/server/resolvers.clj  — Pathom resolvers
├── visualization/simulator.cljc        — Simulation engine
├── visualization/visualizer.cljs       — SVG rendering (pre-compiled)
└── visualization/elk.cljs              — ELK layout engine (pre-compiled)
```

The pre-compiled CLJS visualization UI is served from `resources/public/viz/` on the classpath.

## License

MIT
