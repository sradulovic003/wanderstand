(ns wanderstand.api
  (:require [reitit.ring :as ring]
            [muuntaja.core :as m]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [reitit.ring.middleware.parameters :as parameters]
            [wanderstand.db :as db]
            [wanderstand.user :as user]
            [wanderstand.bazaar :as bazaar]
            [wanderstand.organizer :as organizer]))

(defn error-response [e]
  (let [type (:type (ex-data e))
        message (.getMessage e)]
    (cond
      (= type :validation-error) {:status 400 :body {:message message}}
      (= type :forbidden-error) {:status 403 :body {:message message}}
      (= type :not-found-error) {:status 404 :body {:message message}}
      (= type :invalid-operation-error) {:status 409 :body {:message message}}
      :else {:status 500 :body {:message "Something went wrong"}})))

(defn home-handler [request]
  {:status 200
   :body {:message "Welcome to Wanderstand!"}})

(defn get-users-handler [request]
  {:status 200
   :body (db/get-users)})

(defn get-bazaars-handler [request]
  {:status 200
   :body (db/get-bazaars)})

(defn open-bazaar-handler [request]
  (try
    (let [data (:body-params request)
          current-user (db/find-user (:user-id data))]
      (user/check-role current-user :organizer)
      (let [new-bazaar (bazaar/open-bazaar (assoc data :organizer-id (:id current-user)))
            saved (db/insert-bazaar! new-bazaar)]
        {:status 201
         :body saved}))
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn close-bazaar-handler [request]
  (try
    (let [id (parse-long (get-in request [:path-params :id]))
          current-user (db/find-user (:user-id (:body-params request)))
          old-bazaar (db/find-bazaar id)]
      (user/check-role current-user :organizer)
      (if (nil? old-bazaar)
        {:status 404
         :body {:message "Bazaar not found"}}
        (do
          (organizer/check-owner current-user old-bazaar)
          (let [closed (bazaar/close-bazaar old-bazaar)
                saved (db/update-bazaar-status! (:id closed) (:status closed))]
            {:status 200
             :body saved}))))
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn apply-handler [request]
  (try
    (let [id (parse-long (get-in request [:path-params :id]))
          current-user (db/find-user (:user-id (:body-params request)))
          old-bazaar (db/find-bazaar id)]
      (user/check-role current-user :vendor)
      (if (nil? old-bazaar)
        {:status 404
         :body {:message "Bazaar not found"}}
        (do
          (bazaar/apply-to-bazaar old-bazaar (:id current-user))
          (let [saved (db/insert-application! id (:id current-user))]
            {:status 201
             :body saved}))))
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn get-bazaar-handler [request]
  (let [id (parse-long (get-in request [:path-params :id]))
        bazaar (db/find-bazaar id)]
    (if (nil? bazaar)
      {:status 404
       :body {:message "Bazaar not found"}}
      {:status 200
       :body bazaar})))

(def app
  (ring/ring-handler
    (ring/router
      [["/" {:get home-handler}]
       ["/users" {:get get-users-handler}]
       ["/bazaars" {:get get-bazaars-handler
                    :post open-bazaar-handler}]
       ["/bazaars/:id" {:get get-bazaar-handler}]
       ["/bazaars/:id/close" {:put close-bazaar-handler}]
       ["/bazaars/:id/apply" {:post apply-handler}]]
      {:data {:muuntaja m/instance
              :middleware [parameters/parameters-middleware
                           muuntaja/format-middleware]}})))