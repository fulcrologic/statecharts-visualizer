# Spec: Remote Pathom Proxy

**Status**: backlog
**Priority**: P1
**Created**: 2026-02-25
**Blocked by**: repo-scaffold
**Owner**: —

## Context

When the user has an existing Fulcro/Pathom server with statechart resolvers, the visualizer can proxy all Pathom queries to it. The viz UI runs locally but data comes from the remote.

## Requirements

1. `proxy.clj` with `make-proxy-handler` function
2. Takes base URL (e.g., `http://localhost:3000/api`)
3. Returns a Ring handler that:
   - Reads Transit JSON body from incoming request
   - Forwards it as HTTP POST to the remote URL with same content type
   - Returns the remote's Transit response directly (passthrough)
4. Handle connection errors gracefully (return error response, don't crash)
5. Set appropriate timeouts (connect: 5s, read: 30s)

## Affected Modules

- `src/main/com/fulcrologic/statecharts/visualizer/proxy.clj` (NEW)

## Approach

Use `clj-http` or raw `java.net.http.HttpClient` (Java 11+) to forward requests. Since we're just proxying Transit bytes, no need to decode/re-encode — read the request body bytes and forward them.

Actually, to avoid adding another dependency, use `java.net.http.HttpClient` directly:
```clojure
(import '[java.net.http HttpClient HttpRequest HttpRequest$BodyPublishers HttpResponse$BodyHandlers])
```

The proxy handler reads the raw body bytes from the Ring request, creates an HTTP POST to the remote URL, and streams the response back.

## Verification

1. [ ] Proxy forwards Transit body to remote URL
2. [ ] Remote response is returned to client unchanged
3. [ ] Connection timeout returns error response (not exception)
4. [ ] Read timeout returns error response
5. [ ] Invalid remote URL returns meaningful error at startup
