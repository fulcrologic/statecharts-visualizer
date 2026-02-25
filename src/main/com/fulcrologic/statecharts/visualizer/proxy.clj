(ns com.fulcrologic.statecharts.visualizer.proxy
  "Ring handler that proxies POST requests to a remote Pathom endpoint.
   Uses java.net.http.HttpClient (Java 11+) — no extra dependencies."
  (:import
    [java.net URI]
    [java.net.http HttpClient HttpRequest HttpRequest$BodyPublishers HttpResponse$BodyHandlers]
    [java.time Duration]))

(defn make-proxy-handler
  "Returns a Ring handler that proxies POST requests to `base-url`.

   Validates `base-url` at construction time — throws if malformed.
   The handler:
   - Reads raw body bytes from the Ring request :body input stream
   - Forwards them as an HTTP POST to `base-url` with the same Content-Type
   - Returns the remote response with its status, Content-Type, and body bytes

   On any error returns a 502 response with the error message."
  [base-url]
  (let [uri (URI. base-url)                                ; throws IllegalArgumentException on bad URL
        client (-> (HttpClient/newBuilder)
                   (.connectTimeout (Duration/ofSeconds 5))
                   (.build))]
    (fn [{:keys [body headers]}]
      (try
        (let [content-type (get headers "content-type" "application/transit+json")
              body-bytes   (.readAllBytes body)
              request      (-> (HttpRequest/newBuilder uri)
                               (.POST (HttpRequest$BodyPublishers/ofByteArray body-bytes))
                               (.header "Content-Type" content-type)
                               (.timeout (Duration/ofSeconds 30))
                               (.build))
              response     (.send client request (HttpResponse$BodyHandlers/ofByteArray))]
          {:status  (.statusCode response)
           :headers {"content-type" (-> response .headers (.firstValue "content-type") (.orElse content-type))}
           :body    (java.io.ByteArrayInputStream. (.body response))})
        (catch Exception e
          {:status  502
           :headers {"content-type" "text/plain"}
           :body    (str "Proxy error: " (.getMessage e))})))))
