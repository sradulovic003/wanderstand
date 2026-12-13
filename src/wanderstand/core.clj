(ns wanderstand.core
  (:require [ring.adapter.jetty :as jetty]
            [wanderstand.api :as api])
  (:gen-class))

(defn -main [& args]
  (println "Wanderstand is running on http://localhost:3000")
  (jetty/run-jetty api/app {:port 3000}))