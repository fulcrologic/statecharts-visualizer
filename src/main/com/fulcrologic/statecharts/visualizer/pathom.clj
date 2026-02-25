(ns com.fulcrologic.statecharts.visualizer.pathom
  "Pathom 2 parser setup for the statechart visualizer API."
  (:require
    [com.fulcrologic.statecharts :as sc]
    [com.fulcrologic.statecharts.visualization.server.resolvers :as resolvers]
    [com.wsscode.pathom.connect :as pc]
    [com.wsscode.pathom.core :as p]
    [taoensso.timbre :as log]))

(defn make-parser
  "Creates a Pathom 2 parser pre-configured with all visualization resolvers.

  Takes a map of statechart infrastructure instances:

  * `:registry` - A StatechartRegistry instance (resolvers use `::sc/statechart-registry`)
  * `:store` - A WorkingMemoryStore instance (resolvers use `::sc/working-memory-store`)
  * `:processor` - A Processor instance (resolvers use `::sc/processor`)

  Returns a `(fn [eql-query] result-map)` that processes EQL queries using the
  configured resolvers with the supplied statechart env injected."
  [{:keys [registry store processor]}]
  (let [parser (p/parser
                 {::p/env     {::p/reader               [p/map-reader
                                                          pc/reader2
                                                          pc/open-ident-reader
                                                          p/env-placeholder-reader]
                               ::p/placeholder-prefixes #{">"}
                               ::pc/mutation-join-globals [:tempids]}
                  ::p/mutate  pc/mutate
                  ::p/plugins [(pc/connect-plugin {::pc/register resolvers/resolvers})
                               p/error-handler-plugin
                               p/request-cache-plugin]})]
    (fn [eql-query]
      (try
        (parser {::sc/statechart-registry  registry
                 ::sc/working-memory-store store
                 ::sc/processor            processor}
                eql-query)
        (catch Exception e
          (log/error e "Error processing visualization query:" eql-query)
          {::p/errors [{:message (.getMessage e)
                        :type    :query-error}]})))))
