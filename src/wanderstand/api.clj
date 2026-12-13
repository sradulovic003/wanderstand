(ns wanderstand.api
  (:require [reitit.ring :as ring]
            [muuntaja.core :as m]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [reitit.ring.middleware.parameters :as parameters]))

(defn home-handler [request]
  {:status 200
   :body {:message "Welcome to Wanderstand!"}})

(def app
  (ring/ring-handler
    (ring/router
      [["/" {:get home-handler}]]
      {:data {:muuntaja m/instance
              :middleware [parameters/parameters-middleware
                           muuntaja/format-middleware]}})))