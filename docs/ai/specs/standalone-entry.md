# Spec: Standalone Entry Point

**Status**: backlog
**Priority**: P0
**Created**: 2026-02-25
**Blocked by**: repo-scaffold
**Owner**: —

## Context

The `-main` entry point parses CLI args and starts the visualization server in one of three modes: namespace scanning, remote proxy, or POST-only.

## Requirements

1. `standalone.clj` with `(:gen-class)` and `-main`
2. Parse `--port PORT` (default 8080)
3. Parse `--namespaces ns1,ns2,...` — split on comma, convert to symbols
4. Parse `--remote URL` — base URL for Pathom proxy
5. Mode 1 (`--namespaces`): require each ns, scan public vars for statechart maps (contain `::sc/elements-by-id`), register in local registry, start server with local Pathom parser
6. Mode 2 (`--remote`): start server with proxy handler forwarding to remote URL
7. Mode 3 (neither flag): start server empty, accept charts via POST only
8. Print startup banner with mode, port, and chart count (if scanning)
9. `--help` flag prints usage

## Affected Modules

- `src/main/com/fulcrologic/statecharts/visualizer/standalone.clj` (NEW)

## Approach

Use simple sequential arg parsing (no external CLI lib needed for 3 flags). For namespace scanning, use `require` + `ns-publics` + filter on `::sc/elements-by-id` key in var values. Chart keys derived from var names (e.g., `my.ns/my-chart` → `:my.ns/my-chart`).

## Verification

1. [ ] `--help` prints usage and exits
2. [ ] `--port 9090` starts on port 9090
3. [ ] `--namespaces` requires and scans correctly
4. [ ] No flags starts in POST-only mode
5. [ ] Invalid args print error + usage
