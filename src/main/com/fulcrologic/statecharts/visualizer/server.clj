(ns com.fulcrologic.statecharts.visualizer.server
  "Ring HTTP server for the statechart visualizer.

  Usage:

  (require '[com.fulcrologic.statecharts.visualizer.server :as server])

  ;; Create a handler backed by a pathom-handler fn and chart-registry atom
  (def handler (server/make-handler {:pathom-handler my-pathom-fn
                                     :chart-registry  (atom {})}))

  ;; Start server
  (def srv (server/start-server! {:port 8080 :handler handler}))

  ;; Stop server
  (server/stop-server! srv)"
  (:require
    [clojure.edn :as edn]
    [clojure.java.io :as io]
    [cognitect.transit :as transit]
    [ring.adapter.jetty :as jetty]
    [ring.util.response :as response])
  (:import (java.io ByteArrayInputStream ByteArrayOutputStream)
           (org.eclipse.jetty.server Server)))

;;; ---------------------------------------------------------------------------
;;; Transit helpers

(defn transit-read
  "Reads Transit JSON from `body` (String or InputStream) and returns the decoded data."
  [body]
  (let [bytes (if (string? body)
                (.getBytes ^String body "UTF-8")
                (.readAllBytes body))
        in    (ByteArrayInputStream. bytes)]
    (transit/read (transit/reader in :json))))

(defn transit-write
  "Encodes `data` as Transit JSON and returns a UTF-8 String."
  [data]
  (let [out    (ByteArrayOutputStream.)
        writer (transit/writer out :json)]
    (transit/write writer data)
    (.toString out "UTF-8")))

;;; ---------------------------------------------------------------------------
;;; Static file serving

(defn- serve-static
  "Serves a file from classpath at `resource-path`, returning a Ring response map
  with the given `content-type`, or nil when the resource is not found."
  [resource-path content-type]
  (when-let [resource (io/resource resource-path)]
    (-> (response/response (slurp resource))
      (response/content-type content-type))))

(defn- static-file-handler
  "Returns a Ring response for the requested URI, serving files from `public/viz/`
  on the classpath. Unknown paths fall back to `index.html` for SPA routing."
  [request]
  (let [uri  (:uri request)
        path (if (= uri "/")
               "public/viz/index.html"
               (str "public/viz" uri))]
    (cond
      (or (= uri "/") (.endsWith ^String uri ".html"))
      (or (serve-static path "text/html")
        (serve-static "public/viz/index.html" "text/html"))

      (.endsWith ^String uri ".js")
      (serve-static path "application/javascript")

      (.endsWith ^String uri ".css")
      (serve-static path "text/css")

      (.endsWith ^String uri ".map")
      (serve-static path "application/json")

      :else
      (or (serve-static path "application/octet-stream")
        (serve-static "public/viz/index.html" "text/html")))))

;;; ---------------------------------------------------------------------------
;;; Route handlers

(defn- handle-api
  "Handles `POST /api` — decodes a Transit JSON body, delegates to `pathom-handler`,
  and returns a Transit JSON response."
  [pathom-handler request]
  (try
    (let [eql    (transit-read (:body request))
          result (pathom-handler eql)]
      {:status  200
       :headers {"Content-Type" "application/transit+json"}
       :body    (transit-write result)})
    (catch Exception e
      {:status  500
       :headers {"Content-Type" "application/transit+json"}
       :body    (transit-write {:error (.getMessage e)})})))

(defn- handle-register-chart
  "Handles `POST /api/chart` — reads an EDN body of the form
  `{:key k :name n :definition {...}}` and registers the chart definition in
  `chart-registry` (an atom containing a map keyed by `:key`)."
  [chart-registry request]
  (try
    (let [body    (slurp (:body request))
          {:keys [key name definition] :as chart} (edn/read-string body)]
      (if (and key definition)
        (do
          (swap! chart-registry assoc key (assoc chart :name (or name (clojure.core/name key))))
          {:status 200
           :headers {"Content-Type" "application/edn"}
           :body    (pr-str {:ok true :key key})})
        {:status 400
         :headers {"Content-Type" "application/edn"}
         :body    (pr-str {:error "Body must contain :key and :definition"})}))
    (catch Exception e
      {:status 400
       :headers {"Content-Type" "application/edn"}
       :body    (pr-str {:error (.getMessage e)})})))

(defn- preflight-response
  "Returns a 200 OK response for CORS OPTIONS preflight requests."
  []
  {:status 200
   :headers {}
   :body    ""})

;;; ---------------------------------------------------------------------------
;;; CORS middleware

(defn- wrap-cors
  "Adds CORS headers to every response from `handler`, allowing any origin."
  [handler]
  (fn [request]
    (let [resp (if (= :options (:request-method request))
                 (preflight-response)
                 (handler request))]
      (update resp :headers merge
        {"Access-Control-Allow-Origin"  "*"
         "Access-Control-Allow-Headers" "content-type"
         "Access-Control-Allow-Methods" "GET,POST,OPTIONS"}))))

;;; ---------------------------------------------------------------------------
;;; Public API

(defn make-handler
  "Returns a Ring handler that routes requests for the visualizer.

   `config` is a map with:

   * `:pathom-handler` - A 1-arg fn `(fn [eql] result)` invoked for `POST /api`
   * `:chart-registry`  - An atom (map) where `POST /api/chart` registrations are stored"
  [{:keys [pathom-handler chart-registry]}]
  (-> (fn [request]
        (let [uri    (:uri request)
              method (:request-method request)]
          (cond
            (and (= :post method) (= "/api" uri))
            (handle-api pathom-handler request)

            (and (= :post method) (= "/api/chart" uri))
            (handle-register-chart chart-registry request)

            :else
            (or (static-file-handler request)
              {:status 404 :headers {} :body "Not found"}))))
    (wrap-cors)))

(defn start-server!
  "Starts a Jetty HTTP server.

   `config` is a map with:

   * `:port`    - TCP port to listen on (default `8080`)
   * `:handler` - Ring handler fn (see `make-handler`)

   Returns the Jetty `Server` instance, which can be passed to `stop-server!`."
  [{:keys [port handler] :or {port 8080}}]
  (jetty/run-jetty handler {:port port :join? false}))

(defn stop-server!
  "Stops the Jetty `server` instance returned by `start-server!`."
  [^Server server]
  (when server
    (.stop server)))
