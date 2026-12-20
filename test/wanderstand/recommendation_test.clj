(ns wanderstand.recommendation-test
  (:require [midje.sweet :refer :all]
            [wanderstand.recommendation :refer :all]))

(def test-stands
  [{:id 1 :city "Beograd" :category :jewelry}
   {:id 2 :city "Beograd" :category :jewelry}
   {:id 3 :city "Beograd" :category :food}
   {:id 4 :city "Beograd" :category :ceramics}
   {:id 6 :city "Novi Sad" :category :art}
   {:id 9 :city "Beograd" :category :art}
   {:id 10 :city "Beograd" :category :food}])

(def test-ratings
  [{:visitor-id 7 :stand-id 1 :rating 5}
   {:visitor-id 7 :stand-id 3 :rating 4}
   {:visitor-id 7 :stand-id 4 :rating 2}
   {:visitor-id 8 :stand-id 1 :rating 5}
   {:visitor-id 8 :stand-id 3 :rating 3}
   {:visitor-id 8 :stand-id 4 :rating 4}
   {:visitor-id 8 :stand-id 2 :rating 5}
   {:visitor-id 8 :stand-id 10 :rating 4}
   {:visitor-id 8 :stand-id 9 :rating 2}
   {:visitor-id 8 :stand-id 6 :rating 5}])

(fact "Visitor gets stands from own city that are predicted as good, best first"
      (let [result (recommend test-ratings test-stands 7 "Beograd")]
        (map (fn [s] (:id s)) result) => [2 10]
        (:predicted-rating (first result)) => 5.0))

(fact "Visitor without similar visitors gets no recommendations"
      (recommend [{:visitor-id 7 :stand-id 1 :rating 5}] test-stands 7 "Beograd") => [])

(fact "Reason is the most similar visitor who rated the stand"
      (let [ratings (conj test-ratings
                          {:visitor-id 10 :stand-id 1 :rating 1}
                          {:visitor-id 10 :stand-id 2 :rating 1})]
        (best-reason ratings 7 2) => {:visitor-id 8 :similarity 0.5 :rating 5}))

(fact "Every recommendation has a reason"
      (let [result (recommend test-ratings test-stands 7 "Beograd")]
        (:visitor-id (:reason (first result))) => 8))

(fact "Visitor without ratings gets stands from favorite categories, best average first"
      (let [result (recommend-by-favorites test-ratings test-stands [:food] "Beograd")]
        (map (fn [s] (:id s)) result) => [10 3]
        (:reason (first result)) => {:favorite-category :food}))

(fact "Stands with low average are not recommended by favorites"
      (recommend-by-favorites test-ratings test-stands [:ceramics] "Beograd") => [])

(fact "New visitor gets the best rated stands in the city"
      (let [result (recommend-top-rated test-ratings test-stands "Beograd")]
        (map (fn [s] (:id s)) result) => [1 2 10 3]
        (:reason (first result)) => {:top-rated true}))

(fact "Visitor with ratings gets recommendations by similar visitors"
      (map (fn [s] (:id s)) (recommend-for-visitor test-ratings test-stands 7 "Beograd" [])) => [2 10]
      (map (fn [s] (:id s)) (recommend-for-visitor test-ratings test-stands 7 "Beograd" [:food])) => [2 10])

(fact "Visitor with only favorite categories gets recommendations by favorites"
      (map (fn [s] (:id s)) (recommend-for-visitor test-ratings test-stands 11 "Beograd" [:food])) => [10 3])

(fact "New visitor gets the best rated stands"
      (map (fn [s] (:id s)) (recommend-for-visitor test-ratings test-stands 11 "Beograd" [])) => [1 2 10 3])

(fact "Visitor without similar visitors gets recommendations by favorites"
      (let [stands (conj test-stands {:id 11 :city "Beograd" :category :clothes})
            ratings (conj test-ratings {:visitor-id 11 :stand-id 11 :rating 5})]
        (map (fn [s] (:id s)) (recommend-for-visitor ratings stands 11 "Beograd" [:food])) => [10 3]))