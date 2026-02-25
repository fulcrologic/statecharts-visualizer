# Spec: Port Viz App Shell from Statecharts Examples

**Status**: backlog
**Priority**: P0
**Created**: 2026-02-25
**Blocked by**: cljs-build-infra
**Owner**: —

## Context

The visualization app shell (Fulcro app init, UI components, mutations) lives in `src/examples/` of the statecharts repo and doesn't ship in the JAR. It needs to be ported to this repo under a new namespace prefix. The core visualization components (`visualizer.cljs`, `elk.cljs`, `simulator.cljc`) stay in the statecharts JAR and are used as dependencies.

## Requirements

1. Port the following files to `src/main/com/fulcrologic/statecharts/visualizer/app/`:
   - `main.cljs` — shadow-cljs entry point (init + refresh)
   - `client.cljs` — Fulcro app creation with HTTP remote
   - `ui.cljs` — All UI components (ChartSelector, ChartViewer, mode selector, event/guard panels)
   - `model/chart.cljs` — RAD attributes for chart data

2. Update namespace prefixes from `com.fulcrologic.statecharts.visualization.app.*` to `com.fulcrologic.statecharts.visualizer.app.*`

3. Keep requires pointing to statecharts JAR namespaces:
   - `com.fulcrologic.statecharts.visualization.visualizer` (from JAR)
   - `com.fulcrologic.statecharts.visualization.simulator` (from JAR)
   - `com.fulcrologic.statecharts.visualization.elk` (from JAR)

4. The HTTP remote in client.cljs should point to `/api` (same origin — the standalone server handles both)

5. Adjust the app mount point to match `index.html` (`#app` div)

## Source Files to Port

From `/Users/tonykay/fulcrologic/statecharts/src/examples/com/fulcrologic/statecharts/visualization/app/`:
- `main.cljs` → `src/main/.../visualizer/app/main.cljs`
- `client.cljs` → `src/main/.../visualizer/app/client.cljs`
- `ui.cljs` → `src/main/.../visualizer/app/ui.cljs`
- `model/chart.cljs` → `src/main/.../visualizer/app/model/chart.cljs`

## Approach

1. Read each source file from the statecharts examples
2. Copy to new location with updated namespace
3. Update all cross-references between files (e.g., `visualization.app.ui` → `visualizer.app.ui`)
4. Verify requires to visualization components still use the original statecharts namespaces
5. Ensure the Fulcro app remote URL is `/api` (relative, not hardcoded host)

## Verification

1. [ ] All 4 files exist in new location with correct namespaces
2. [ ] No references to `com.fulcrologic.statecharts.visualization.app.*` (old prefix)
3. [ ] References to `com.fulcrologic.statecharts.visualization.{visualizer,simulator,elk}` preserved (these come from the statecharts JAR)
4. [ ] `shadow-cljs compile viz` succeeds with the ported files
5. [ ] UI loads in browser and shows chart selector
