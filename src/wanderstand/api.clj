(ns wanderstand.api
  (:require [reitit.ring :as ring]
            [muuntaja.core :as m]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [reitit.ring.middleware.parameters :as parameters]
            [wanderstand.db :as db]
            [wanderstand.user :as user]
            [wanderstand.bazaar :as bazaar]
            [wanderstand.organizer :as organizer]
            [wanderstand.visitor :as visitor]
            [wanderstand.vendor :as vendor]
            [wanderstand.rating :as rating]
            [wanderstand.recommendation :as recommendation]
            [wanderstand.wander :as wander]
            [wanderstand.evaluation :as evaluation]))

(defn error-response [e]
  (let [type (:type (ex-data e))
        message (.getMessage e)]
    (cond
      (= type :validation-error) {:status 400 :body {:message message}}
      (= type :forbidden-error) {:status 403 :body {:message message}}
      (= type :not-found-error) {:status 404 :body {:message message}}
      (= type :invalid-operation-error) {:status 409 :body {:message message}}
      :else {:status 500 :body {:message "Something went wrong"}})))

(defn find-bazaar-or-error [id]
  (let [bazaar (db/find-bazaar id)]
    (if (nil? bazaar)
      (throw (ex-info "Bazaar not found" {:type :not-found-error}))
      bazaar)))

(defn find-stand-or-error [id]
  (let [stand (db/find-stand id)]
    (if (nil? stand)
      (throw (ex-info "Stand not found" {:type :not-found-error}))
      stand)))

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
          current-user (db/find-user (:user-id (:body-params request)))]
      (user/check-role current-user :organizer)
      (let [old-bazaar (find-bazaar-or-error id)]
        (organizer/check-owner current-user old-bazaar)
        (let [closed (bazaar/close-bazaar old-bazaar)]
          {:status 200
           :body (db/update-bazaar-status! (:id closed) (:status closed))})))
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn apply-handler [request]
  (try
    (let [id (parse-long (get-in request [:path-params :id]))
          current-user (db/find-user (:user-id (:body-params request)))]
      (user/check-role current-user :vendor)
      (let [old-bazaar (find-bazaar-or-error id)]
        (bazaar/apply-to-bazaar old-bazaar (:id current-user))
        {:status 201
         :body (db/insert-application! id (:id current-user))}))
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn accept-handler [request]
  (try
    (let [id (parse-long (get-in request [:path-params :id]))
          data (:body-params request)
          current-user (db/find-user (:user-id data))
          vendor-id (:vendor-id data)]
      (user/check-role current-user :organizer)
      (let [old-bazaar (find-bazaar-or-error id)]
        (organizer/check-owner current-user old-bazaar)
        (organizer/accept-applicant old-bazaar vendor-id)
        {:status 200
         :body (db/accept-application! id vendor-id)}))
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn reject-handler [request]
  (try
    (let [id (parse-long (get-in request [:path-params :id]))
          data (:body-params request)
          current-user (db/find-user (:user-id data))
          vendor-id (:vendor-id data)]
      (user/check-role current-user :organizer)
      (let [old-bazaar (find-bazaar-or-error id)]
        (organizer/check-owner current-user old-bazaar)
        (organizer/reject-applicant old-bazaar vendor-id)
        {:status 200
         :body (db/delete-application! id vendor-id)}))
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn get-bazaar-handler [request]
  (try
    (let [id (parse-long (get-in request [:path-params :id]))]
      {:status 200
       :body (find-bazaar-or-error id)})
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn get-stand-handler [request]
  (try
    (let [id (parse-long (get-in request [:path-params :id]))]
      {:status 200
       :body (find-stand-or-error id)})
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn get-stands-handler [request]
  (try
    (let [city (get (:query-params request) "city")
          category (get (:query-params request) "category")
          all-stands (db/get-stands)
          by-city (if (not (seq city))
                    all-stands
                    (visitor/search-stands all-stands city))
          by-category (if (not (seq category))
                        by-city
                        (visitor/search-stands-by-category by-city (keyword category)))]
      {:status 200
       :body by-category})
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn post-stand-handler [request]
  (try
    (let [data (:body-params request)
          current-user (db/find-user (:user-id data))]
      (user/check-role current-user :vendor)
      (let [new-stand (vendor/post-stand (assoc data
                                                :vendor-id (:id current-user)
                                                :category (keyword (:category data))))]
        {:status 201
         :body (db/insert-stand! new-stand)}))
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn rate-stand-handler [request]
  (try
    (let [stand-id (parse-long (get-in request [:path-params :id]))
          data (:body-params request)
          current-user (db/find-user (:user-id data))
          value (:rating data)]
      (user/check-role current-user :visitor)
      (find-stand-or-error stand-id)
      (rating/valid-rating? value)
      {:status 200
       :body (db/save-rating! (:id current-user) stand-id value)})
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn add-favorite-category-handler [request]
  (try
    (let [visitor-id (parse-long (get-in request [:path-params :id]))
          category (keyword (get-in request [:path-params :category]))
          current-user (db/find-user (:user-id (:body-params request)))]
      (user/check-role current-user :visitor)
      (user/check-same-user current-user visitor-id)
      {:status 200
       :body (db/add-favorite-category! visitor-id category)})
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn remove-favorite-category-handler [request]
  (try
    (let [visitor-id (parse-long (get-in request [:path-params :id]))
          category (keyword (get-in request [:path-params :category]))
          current-user (db/find-user (:user-id (:body-params request)))]
      (user/check-role current-user :visitor)
      (user/check-same-user current-user visitor-id)
      {:status 200
       :body (db/remove-favorite-category! visitor-id category)})
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn reason-text [reason]
  (cond
    (not (nil? (:visitor-id reason)))
    (str (:username (db/find-user (:visitor-id reason))) " has similar taste and rated this stand " (:rating reason))
    (not (nil? (:favorite-category reason)))
    (str "You like " (name (:favorite-category reason)))
    :else "One of the best rated stands in your city"))

(defn find-query-user [request]
  (let [user-id-text (get (:query-params request) "user-id")]
    (if (nil? user-id-text)
      nil
      (db/find-user (parse-long user-id-text)))))

(defn visitor-recommendations [visitor-id]
  (let [ratings (db/get-ratings)
        stands (db/get-stands)
        city (db/find-visitor-city visitor-id)
        favorite-categories (db/get-favorite-categories visitor-id)
        recommendations (recommendation/recommend-for-visitor ratings stands visitor-id city favorite-categories)]
    (map (fn [s] (assoc s :reason (reason-text (:reason s)))) recommendations)))

(defn get-recommendations-handler [request]
  (try
    (let [visitor-id (parse-long (get-in request [:path-params :id]))
          current-user (find-query-user request)]
      (user/check-role current-user :visitor)
      (user/check-same-user current-user visitor-id)
      {:status 200
       :body (visitor-recommendations visitor-id)})
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn get-walk-handler [request]
  (try
    (let [visitor-id (parse-long (get-in request [:path-params :id]))
          current-user (find-query-user request)
          from (get (:query-params request) "from")
          to (get (:query-params request) "to")]
      (user/check-role current-user :visitor)
      (user/check-same-user current-user visitor-id)
      (wander/valid-walk-times? from to)
      {:status 200
       :body (wander/plan-walk (visitor-recommendations visitor-id) from to)})
    (catch clojure.lang.ExceptionInfo e
      (error-response e))))

(defn get-evaluation-handler [request]
  {:status 200
   :body (evaluation/evaluate (db/get-ratings))})

(def app
  (ring/ring-handler
    (ring/router
      [["/" {:get home-handler}]
       ["/users" {:get get-users-handler}]
       ["/bazaars" {:get get-bazaars-handler
                    :post open-bazaar-handler}]
       ["/bazaars/:id" {:get get-bazaar-handler}]
       ["/bazaars/:id/close" {:put close-bazaar-handler}]
       ["/bazaars/:id/apply" {:post apply-handler}]
       ["/bazaars/:id/accept" {:put accept-handler}]
       ["/bazaars/:id/reject" {:put reject-handler}]
       ["/stands" {:get get-stands-handler
                   :post post-stand-handler}]
       ["/stands/:id" {:get get-stand-handler}]
       ["/stands/:id/ratings" {:post rate-stand-handler}]
       ["/visitors/:id/categories/:category" {:post add-favorite-category-handler
                                              :delete remove-favorite-category-handler}]
       ["/visitors/:id/recommendations" {:get get-recommendations-handler}]
       ["/visitors/:id/walk" {:get get-walk-handler}]
       ["/evaluation" {:get get-evaluation-handler}]]
      {:data {:muuntaja m/instance
              :middleware [parameters/parameters-middleware
                           muuntaja/format-middleware]}})))