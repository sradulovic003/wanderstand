(ns wanderstand.rating)

(defn valid-rating? [rating]
  (cond
    (nil? rating) (throw (ex-info "Rating is required" {:type :validation-error}))
    (not (integer? rating)) (throw (ex-info "Rating must be a number" {:type :validation-error}))
    (or (< rating 1) (> rating 5)) (throw (ex-info "Rating must be between 1 and 5" {:type :validation-error}))
    :else true))

(defn stand-average [ratings stand-id]
  (let [stand-ratings (filter (fn [r] (= (:stand-id r) stand-id)) ratings)
        values (map (fn [r] (:rating r)) stand-ratings)]
    (if (empty? stand-ratings)
      nil
      (double (/ (reduce + values) (count values))))))