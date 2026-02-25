# Spec: Server Handler

**Status**: backlog
**Priority**: P1
**Created**: 2026-02-25
**Blocked by**: repo-scaffold
**Owner**: —

## Context

Ring HTTP handler serving the viz UI, Pathom API, and POST chart registration. Adapted from `src/examples/.../visualization/server.clj` in the statecharts repo but restructured as a library.

## Requirements

1. `server.clj` with `start-server!` and `stop-server!` lifecycle
2. Route `/api` POST → Pathom handler (Transit JSON encoded EQL)
3. Route `POST /api/chart` → register chart from EDN body `{:key :name :definition {...}}`
4. Route `/*` → serve static files from `resources/public/viz/` classpath
5. CORS headers on all responses
6. Transit read/write helpers for request/response encoding
7. `make-handler` takes a config map `{:pathom-handler fn, :chart-registry atom}` and returns Ring handler
8. Registered charts (via POST) stored in an atom, accessible to Pathom resolvers

## Affected Modules

- `src/main/com/fulcrologic/statecharts/visualizer/server.clj` (NEW)

## Approach

Adapt from the existing `visualization/server.clj` in statecharts examples. Key differences:
- Configurable handler (not hardcoded parser)
- POST /api/chart endpoint for ad-hoc chart registration
- Chart registry is an atom of `{keyword chart-definition}`
- Static file serving from classpath (resources/public/viz/)

### Reference Code (from statecharts examples)
The existing server.clj has: transit-read, transit-write, pathom-handler (reads Transit body, runs parser, writes Transit response), static-file-handler (ring.util.response/resource-response), start-server!/stop-server! with jetty.

## Verification

1. [ ] `start-server!` starts jetty on specified port
2. [ ] `stop-server!` gracefully shuts down
3. [ ] GET `/` serves index.html from classpath
4. [ ] POST `/api` with Transit body returns Transit response
5. [ ] POST `/api/chart` with EDN body registers chart
6. [ ] CORS headers present on responses
