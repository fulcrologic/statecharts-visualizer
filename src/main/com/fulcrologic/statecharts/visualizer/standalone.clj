(ns com.fulcrologic.statecharts.visualizer.standalone
  "Entry point for the standalone visualization server.

   Parses CLI arguments and starts the server in one of three modes:
   1. Namespace scanning  — `--namespaces ns1,ns2,...`
   2. Remote proxy        — `--remote URL`
   3. POST-only           — (no mode flag)"
  (:gen-class)
  (:require
    [clojure.string :as str]
    [com.fulcrologic.statecharts :as sc]
    [com.fulcrologic.statecharts.simple :as simple]
    [com.fulcrologic.statecharts.visualizer.pathom :as pathom]
    [com.fulcrologic.statecharts.visualizer.proxy :as proxy]
    [com.fulcrologic.statecharts.visualizer.server :as server]))

(defn print-usage
  "Prints CLI usage information to stdout."
  []
  (println "Usage: standalone [OPTIONS]")
  (println)
  (println "Options:")
  (println "  --port PORT         Port to listen on (default: 8080)")
  (println "  --namespaces NS     Comma-separated namespaces to scan for statecharts")
  (println "  --remote URL        Proxy Pathom queries to this remote URL")
  (println "  --help              Show this help message")
  (println)
  (println "Modes:")
  (println "  --namespaces  Load charts from local namespaces and serve via Pathom")
  (println "  --remote      Forward Pathom queries to a remote server")
  (println "  (neither)     Accept chart definitions via POST /api/chart"))

(defn parse-args
  "Parses a CLI `args` vector into an options map. Returns a map with:

   * `:port`       — Integer port (default 8080)
   * `:namespaces` — Vector of namespace name strings, or nil
   * `:remote`     — Remote base URL string, or nil
   * `:help`       — Boolean, true if --help was given
   * `:unknown`    — Vector of unrecognized tokens, or nil"
  [args]
  (loop [remaining args
         opts {:port 8080}]
    (if (empty? remaining)
      opts
      (let [flag (first remaining)
            rest-args (rest remaining)]
        (cond
          (= "--port" flag)
          (recur (rest rest-args)
                 (assoc opts :port (Integer/parseInt (first rest-args))))

          (= "--namespaces" flag)
          (recur (rest rest-args)
                 (assoc opts :namespaces (str/split (first rest-args) #",")))

          (= "--remote" flag)
          (recur (rest rest-args)
                 (assoc opts :remote (first rest-args)))

          (= "--help" flag)
          (recur rest-args
                 (assoc opts :help true))

          (= "--" flag)
          (recur rest-args opts)

          :else
          (recur rest-args
                 (update opts :unknown (fnil conj []) flag)))))))

(defn- statechart-var?
  "Returns true if `v` is a Var holding a statechart map (contains `::sc/elements-by-id`)."
  [v]
  (try
    (and (map? @v) (contains? @v ::sc/elements-by-id))
    (catch Exception _ false)))

(defn scan-namespace-charts!
  "Requires the namespace named by `ns-str`, scans its public vars for statechart maps
   (maps containing `::sc/elements-by-id`), and registers each one into `env` under
   the key `(keyword ns-str var-name)`. Returns the number of charts registered."
  [env ns-str]
  (require (symbol ns-str))
  (let [publics (ns-publics (symbol ns-str))
        charts  (into [] (filter (fn [[_ v]] (statechart-var? v))) publics)]
    (doseq [[sym v] charts]
      (simple/register! env (keyword ns-str (str sym)) @v))
    (count charts)))

(defn- start-local-mode!
  "Creates a local statechart env, optionally populates it by scanning `namespaces`,
   builds a Pathom handler, and starts the server on `port`."
  [port namespaces]
  (let [env         (simple/simple-env)
        {::sc/keys [statechart-registry
                    working-memory-store
                    processor]} env
        chart-count (reduce + 0 (mapv #(scan-namespace-charts! env %) (or namespaces [])))
        pathom-fn   (pathom/make-parser {:registry  statechart-registry
                                         :store     working-memory-store
                                         :processor processor})
        chart-reg   (atom {})
        handler     (server/make-handler {:pathom-handler pathom-fn
                                          :chart-registry chart-reg})]
    (if (seq namespaces)
      (do
        (println "Statecharts Visualizer — namespace mode")
        (println (str "  Port:               " port))
        (println (str "  Namespaces:         " (str/join ", " namespaces)))
        (println (str "  Charts registered:  " chart-count)))
      (do
        (println "Statecharts Visualizer — POST-only mode")
        (println (str "  Port:               " port))
        (println "  POST chart definitions to /api/chart")))
    (server/start-server! {:port    port
                           :handler handler})))

(defn -main
  "Entry point. Parses `args`, validates them, and starts the server in the
   appropriate mode (namespace scan, remote proxy, or POST-only)."
  [& args]
  (let [{:keys [port namespaces remote help unknown]} (parse-args args)]
    (when (seq unknown)
      (println "Unknown arguments:" (str/join " " unknown))
      (println)
      (print-usage)
      (System/exit 1))

    (when help
      (print-usage)
      (System/exit 0))

    (when (and namespaces remote)
      (println "Error: --namespaces and --remote are mutually exclusive.")
      (println)
      (print-usage)
      (System/exit 1))

    (cond
      remote
      (let [proxy-fn  (proxy/make-proxy-handler remote)
            chart-reg (atom {})
            handler   (server/make-handler {:pathom-handler proxy-fn
                                            :chart-registry chart-reg})]
        (println "Statecharts Visualizer — remote proxy mode")
        (println (str "  Port:   " port))
        (println (str "  Remote: " remote))
        (server/start-server! {:port    port
                               :handler handler}))

      :else
      (start-local-mode! port namespaces))))
