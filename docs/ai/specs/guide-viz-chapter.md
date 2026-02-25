# Spec: Guide.adoc Visualization Chapter

**Status**: backlog
**Priority**: P1
**Created**: 2026-02-25
**Owner**: —

## Context

Add a new chapter to the statecharts Guide.adoc documenting visualization capabilities: diagram rendering, interactive simulation, live monitoring, and the standalone visualizer server.

## Requirements

1. Insert after the Testing chapter (line ~2108), before "Relationship to SCXML"
2. Cover: Simulator API, Diagram Labels, Standalone Server, Embedding in Own Server, Live Monitoring, POST API
3. Include code examples for each section
4. Reference the `com.fulcrologic/statecharts-visualizer` artifact for standalone usage
5. Show the "one-liner" UX for each mode (namespace scanning, proxy, POST)

## Affected Modules

- `/Users/tonykay/fulcrologic/statecharts/Guide.adoc` (EDIT — in statecharts repo, not this repo)

## Approach

### Chapter Outline

```
= Visualization and Simulation

Overview paragraph.

== The Simulator API
- Pure CLJ/CLJS, no server deps
- start-simulation!, send-event!, toggle-guard!, reset-simulation!
- extract-guards, available-events
- Code example

== Diagram Labels
- :diagram/label on script elements
- :diagram/condition on transitions
- Example

== Standalone Visualization Server
- Install: add dep
- Three modes with CLI examples
- REPL usage

== Embedding in Your Own Server
- Adding resolvers to existing Pathom
- Required env keys
- Code example

== Live Session Monitoring
- Connected mode
- search-for-sessions multimethod

== POST API for External Tools
- POST /api/chart
- Babashka example
```

## Verification

1. [ ] `make docs/index.html` renders new chapter without errors
2. [ ] All code examples are syntactically correct
3. [ ] Chapter appears between Testing and SCXML Relationship
4. [ ] Cross-references to API namespaces are accurate
