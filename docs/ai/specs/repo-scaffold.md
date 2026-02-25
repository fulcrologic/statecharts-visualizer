# Spec: Repository Scaffold

**Status**: backlog
**Priority**: P0
**Created**: 2026-02-25
**Owner**: —

## Context

Create the foundational project files for `com.fulcrologic/statecharts-visualizer`. This is a standalone Clojure artifact that depends on `com.fulcrologic/statecharts` and provides a visualization server with ring/jetty/pathom/transit.

## Requirements

1. `deps.edn` with paths `["src/main" "resources"]` and all runtime deps
2. `pom.xml` for Maven publishing as `com.fulcrologic/statecharts-visualizer`
3. `CLAUDE.md` with project overview and development instructions
4. `.gitignore` covering Clojure/Java/IDE artifacts
5. Alias `:run` for `clj -M:run` launching the standalone server
6. Alias `:test` with kaocha + fulcro-spec as test deps
7. Directory structure: `src/main/com/fulcrologic/statecharts/visualizer/`, `src/test/...`, `resources/public/viz/`

## Affected Modules

- `deps.edn` (NEW)
- `pom.xml` (NEW)
- `CLAUDE.md` (NEW)
- `.gitignore` (NEW)

## Approach

Standard Fulcrologic project layout. Use deps.edn as primary build tool, pom.xml for artifact publishing. Match conventions from the statecharts repo (MIT license, same group-id, guardrails config).

### deps.edn

```clojure
{:paths ["src/main" "resources"]
 :deps  {org.clojure/clojure            {:mvn/version "1.12.0"}
         com.fulcrologic/statecharts     {:mvn/version "1.4.0-RC2"}
         com.wsscode/pathom              {:mvn/version "2.4.0"}
         ring/ring-core                  {:mvn/version "1.15.3"}
         ring/ring-jetty-adapter         {:mvn/version "1.15.3"}
         com.cognitect/transit-clj       {:mvn/version "1.0.333"}}
 :aliases {:run  {:main-opts ["-m" "com.fulcrologic.statecharts.visualizer.standalone"]}
           :test {:extra-paths ["src/test"]
                  :extra-deps  {lambdaisland/kaocha    {:mvn/version "1.91.1392"}
                                fulcrologic/fulcro-spec {:mvn/version "3.2.8"}}}}}
```

### pom.xml Key Points
- groupId: com.fulcrologic
- artifactId: statecharts-visualizer
- version: 1.0.0-SNAPSHOT
- MIT license
- Depends on statecharts, pathom, ring-core, ring-jetty-adapter, transit-clj

## Verification

1. [ ] `clojure -Spath` resolves all deps without error
2. [ ] `clojure -M:run --help` starts without ClassNotFoundException
3. [ ] Directory structure matches plan
4. [ ] pom.xml is valid XML
