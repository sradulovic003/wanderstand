(ns wanderstand.recommendation
   (:require [wanderstand.similarity :as similarity]))

(def min-predicted-rating 3.5)
(def max-recommendations 5)

(defn good-prediction? [stand]
  (and (not (nil? (:predicted-rating stand)))
       (>= (:predicted-rating stand) min-predicted-rating)))

(defn recommend [ratings stands visitor-id city]
  (let [city-stands (filter (fn [s] (= (:city s) city)) stands)
        not-rated (filter (fn [s] (nil? (similarity/rating-of ratings visitor-id (:id s)))) city-stands)
        with-prediction (map (fn [s]
                               (assoc s :predicted-rating (similarity/predict-rating ratings visitor-id (:id s))))
                             not-rated)
        good (filter good-prediction? with-prediction)
        sorted (sort-by (fn [s] (:predicted-rating s)) > good)]
    (take max-recommendations sorted)))
