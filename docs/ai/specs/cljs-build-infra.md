# Spec: CLJS Build Infrastructure

**Status**: backlog
**Priority**: P0
**Created**: 2026-02-25
**Owner**: —

## Context

The visualization UI is a Fulcro/React CLJS app that must be compiled and included in the published JAR. The statecharts JAR provides `elk.cljs`, `visualizer.cljs`, and `simulator.cljc` as CLJS source on the classpath, but the app shell (entry point, Fulcro app setup, UI components) must live in this repo. The compiled JS output must go into this repo's `resources/public/viz/` so it ships in the JAR.

**Critical**: Using `:local/root` for the statecharts dep during dev will expose `src/main` (which includes the .cljs visualization files). But `resources/public/viz/` from the statecharts repo is NOT on the classpath — we must compile our own.

## Requirements

1. `shadow-cljs.edn` with a `:viz` build targeting `:browser`
2. Output dir: `resources/public/viz/js` (inside THIS repo)
3. Entry point: `com.fulcrologic.statecharts.visualizer.app.main/init`
4. `package.json` with npm deps: `elkjs`, `react`, `react-dom`
5. `resources/public/viz/index.html` — minimal HTML shell loading `/js/main.js`
6. During dev: use `:local/root` for statecharts dep so CLJS source is on classpath
7. For release: compiled JS is committed to `resources/public/viz/js/` or built during CI
8. Shadow-cljs deps added to deps.edn (shadow-cljs, fulcro, fulcro-rad, clojurescript)

## Affected Modules

- `shadow-cljs.edn` (NEW)
- `package.json` (NEW)
- `resources/public/viz/index.html` (NEW)
- `deps.edn` (EDIT — add :dev alias with shadow-cljs, fulcro, cljs deps)

## Approach

### shadow-cljs.edn
```edn
{:deps     true
 :dev-http {8090 "resources/public/viz"}
 :builds
 {:viz {:target     :browser
        :output-dir "resources/public/viz/js"
        :asset-path "/js"
        :modules    {:main {:init-fn com.fulcrologic.statecharts.visualizer.app.main/init}}
        :devtools   {:after-load com.fulcrologic.statecharts.visualizer.app.main/refresh}
        :compiler-options {:infer-externs :auto}}}}
```

### deps.edn changes
Add `:dev` alias with:
- extra-paths: `["src/dev"]`
- Override statecharts to `:local/root "../statecharts"` (dev only — CLJS source needs to be on classpath)
- Add: shadow-cljs, fulcro, fulcro-rad, clojurescript, devtools

### package.json
```json
{
  "name": "statecharts-visualizer",
  "private": true,
  "dependencies": {
    "elkjs": "^0.11.0"
  },
  "devDependencies": {
    "react": "^19.0.0",
    "react-dom": "^19.0.0",
    "shadow-cljs": "^3.3.4"
  }
}
```

### index.html
Minimal: `<div id="app">` + `<script src="/js/main.js">`. Copy from statecharts repo's `resources/public/viz/index.html`.

## Verification

1. [ ] `npm install` succeeds
2. [ ] `npx shadow-cljs compile viz` produces `resources/public/viz/js/main.js`
3. [ ] Opening `resources/public/viz/index.html` via shadow dev-http shows the viz UI
4. [ ] The compiled JS does NOT depend on statecharts repo's `resources/` directory
5. [ ] `clj -M:run` serves the compiled UI from this repo's classpath
