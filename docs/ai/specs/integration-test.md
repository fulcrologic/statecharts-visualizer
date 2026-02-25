# Spec: Integration Test — Build and Run

**Status**: backlog
**Priority**: P0
**Created**: 2026-02-25
**Blocked by**: app-shell-port
**Owner**: —

## Context

After the CLJS build infra and app shell are in place, we need to verify the full pipeline works: compile CLJS, start server with namespace scanning, and confirm the UI loads and displays charts.

## Requirements

1. Compile CLJS: `npx shadow-cljs release viz` produces `resources/public/viz/js/main.js`
2. Start server: `clj -M:run -- --namespaces viz-simple` (or similar test chart ns)
3. Verify: HTTP GET `http://localhost:8080/` returns the index.html
4. Verify: HTTP GET `http://localhost:8080/js/main.js` returns the compiled JS
5. Verify: HTTP POST `/api` with a chart list query returns charts
6. Verify: POST `/api/chart` registers an ad-hoc chart

## Approach

Use `:local/root` for the statecharts dep during dev so the CLJS visualization source files are on the classpath. Create a simple test chart namespace in `src/dev/` for namespace scanning mode.

The key validation is that the compiled JS comes from THIS repo's `resources/public/viz/`, NOT from the statecharts repo. To prove this:
- Delete any `resources/public/viz/js/main.js` if it exists
- Run `npx shadow-cljs release viz`
- Confirm the file is recreated in THIS repo
- Start the server and load the UI

## Verification

1. [ ] `npx shadow-cljs release viz` compiles without errors
2. [ ] `resources/public/viz/js/main.js` exists in this repo after build
3. [ ] Server starts and serves UI from this repo's classpath
4. [ ] Chart selector shows scanned charts
5. [ ] Simulator mode works (select chart, toggle guards, send events)
6. [ ] POST /api/chart registers a chart and it appears in the list
