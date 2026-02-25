# Spec: Pathom Parser Setup

**Status**: backlog
**Priority**: P1
**Created**: 2026-02-25
**Blocked by**: repo-scaffold
**Owner**: —

## Context

Wire up Pathom 2 parser with the resolvers that ship in the main statecharts jar (`com.fulcrologic.statecharts.visualization.server.resolvers`). The standalone server needs a working Pathom parser to serve the viz UI.

## Requirements

1. `pathom.clj` with `make-parser` function
2. Takes env config: statechart-registry, working-memory-store, processor
3. Wires in resolvers from `com.fulcrologic.statecharts.visualization.server.resolvers`
4. Returns a function `(fn [eql-query] result-map)`
5. Also needs to support ad-hoc charts from POST endpoint (merge into registry)

## Affected Modules

- `src/main/com/fulcrologic/statecharts/visualizer/pathom.clj` (NEW)

## Approach

Adapt from `src/examples/.../visualization/pathom.clj`. That file creates a Pathom 2 parser with connect plugin, request caching, and error handling. The resolvers namespace provides `registered-charts-resolver`, `chart-definition-resolver`, `session-state-resolver`, `search-for-sessions-resolver`, and `send-event` mutation.

For ad-hoc charts (POST /api/chart), use a custom registry implementation that wraps the standard one and merges in the atom of POST-registered charts.

### Reference: existing pathom.clj pattern
```clojure
(def parser
  (p/parser {::p/plugins [(pc/connect-plugin {::pc/register resolvers/all-resolvers})
                           p/request-cache-plugin
                           p/error-handler-plugin]}))
```

## Verification

1. [ ] `make-parser` returns a callable parser function
2. [ ] Parser resolves `:com.fulcrologic.statecharts/all-charts` query
3. [ ] Parser resolves individual chart definitions
4. [ ] Ad-hoc charts from POST appear in chart list
