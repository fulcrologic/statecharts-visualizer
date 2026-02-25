# CLAUDE.md — statecharts-visualizer

Standalone visualization server for `com.fulcrologic/statecharts`. Serves the viz UI and provides Pathom API for chart exploration, simulation, and live session monitoring.

## Project Overview

**Artifact**: `com.fulcrologic/statecharts-visualizer`
**Depends on**: `com.fulcrologic/statecharts` (resolvers ship in that jar)

### Three Operating Modes

1. **Namespace scanning** (`--namespaces ns1,ns2`) — Scans vars for statechart defs
2. **Remote proxy** (`--remote URL`) — Proxies Pathom queries to existing server
3. **POST** (`POST /api/chart` with EDN) — Accept ad-hoc chart definitions

### Running

```bash
# From this repo
clj -M:run -- --namespaces my.app.charts --port 8080

# As inline dep from another project
clj -Sdeps '{:deps {com.fulcrologic/statecharts-viz {:mvn/version "1.0.0"}}}' \
  -M -m com.fulcrologic.statecharts.visualizer.standalone \
  --namespaces my.app.charts
```

## Project Structure

```
src/main/com/fulcrologic/statecharts/visualizer/
  standalone.clj   — -main, CLI parsing
  server.clj       — Ring handler, static files, CORS
  pathom.clj       — Pathom parser setup
  proxy.clj        — Remote Pathom proxy
resources/public/viz/  — Pre-compiled CLJS viz UI
```

## Key Dependencies

- Resolvers come from `com.fulcrologic.statecharts.visualization.server.resolvers` (in statecharts jar)
- Pathom 2, Ring, Jetty, Transit for server infrastructure
- No CLJS compilation needed — UI is pre-compiled

## Development

```bash
clj -M:run              # Start server (POST-only mode)
clj -M:run -- --help    # Show usage
```

## Project Tracking

Specs live in `docs/ai/specs/`:
- `TRACKER.md` — Status index
- `WORKFLOW.md` — Agent conductor pattern guide
