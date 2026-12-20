(ns wanderstand.recommendation
   (:require [wanderstand.similarity :as similarity]
             [wanderstand.rating :as rating]))

(def min-predicted-rating 3.5)
(def max-recommendations 5)

(defn good-prediction? [stand]
  (and (not (nil? (:predicted-rating stand)))
       (>= (:predicted-rating stand) min-predicted-rating)))

(defn best-reason [ratings visitor-id stand-id]
  (let [stand-ratings (filter (fn [r] (and (= (:stand-id r) stand-id)
                                           (not= (:visitor-id r) visitor-id)))
                              ratings)
        reasons (map (fn [r]
                       {:visitor-id (:visitor-id r)
                        :similarity (similarity/similarity ratings visitor-id (:visitor-id r))
                        :rating (:rating r)})
                     stand-ratings)
        known (filter (fn [r] (not (nil? (:similarity r)))) reasons)]
    (if (empty? known)
      nil
      (first (sort-by (fn [r] (:similarity r)) > known)))))

(defn recommend [ratings stands visitor-id city]
  (let [city-stands (filter (fn [s] (= (:city s) city)) stands)
        not-rated (filter (fn [s] (nil? (similarity/rating-of ratings visitor-id (:id s)))) city-stands)
        with-prediction (map (fn [s]
                               (assoc s :predicted-rating (similarity/predict-rating ratings visitor-id (:id s))))
                             not-rated)
        good (filter good-prediction? with-prediction)
        sorted (sort-by (fn [s] (:predicted-rating s)) > good)
        top (take max-recommendations sorted)]
    (map (fn [s] (assoc s :reason (best-reason ratings visitor-id (:id s)))) top)))

(defn best-by-average [ratings stands]
  (let [with-average (map (fn [s] (assoc s :average-rating (rating/stand-average ratings (:id s))))
                          stands)
        good (filter (fn [s] (and (not (nil? (:average-rating s)))
                                  (>= (:average-rating s) min-predicted-rating)))
                     with-average)
        sorted (sort-by (fn [s] (:average-rating s)) > good)]
    (take max-recommendations sorted)))

(defn recommend-by-favorites [ratings stands favorite-categories city]
  (let [city-stands (filter (fn [s] (= (:city s) city)) stands)
        favorite-stands (filter (fn [s] (some (fn [c] (= c (:category s))) favorite-categories))
                                city-stands)
        top (best-by-average ratings favorite-stands)]
    (map (fn [s] (assoc s :reason {:favorite-category (:category s)})) top)))

(defn recommend-top-rated [ratings stands city]
  (let [city-stands (filter (fn [s] (= (:city s) city)) stands)
        top (best-by-average ratings city-stands)]
    (map (fn [s] (assoc s :reason {:top-rated true})) top)))

(defn recommend-for-visitor [ratings stands visitor-id city favorite-categories]
  (let [new-stands (filter (fn [s] (nil? (similarity/rating-of ratings visitor-id (:id s)))) stands)
        by-similar (recommend ratings stands visitor-id city)
        by-favorites (recommend-by-favorites ratings new-stands favorite-categories city)]
    (cond
      (seq by-similar) by-similar
      (seq by-favorites) by-favorites
      :else (recommend-top-rated ratings new-stands city))))