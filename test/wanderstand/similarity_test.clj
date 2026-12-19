(ns wanderstand.similarity-test
  (:require [midje.sweet :refer :all]
            [wanderstand.similarity :refer :all]))

(fact "Ratings of one visitor can be found"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 8 :stand-id 1 :rating 5}
                     {:visitor-id 7 :stand-id 3 :rating 4}]]
        (count (visitor-ratings ratings 7)) => 2
        (count (visitor-ratings ratings 8)) => 1
        (count (visitor-ratings ratings 9)) => 0))

(fact "Common stands are stands rated by both visitors"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 7 :stand-id 3 :rating 4}
                     {:visitor-id 7 :stand-id 4 :rating 2}
                     {:visitor-id 8 :stand-id 1 :rating 5}
                     {:visitor-id 8 :stand-id 4 :rating 4}
                     {:visitor-id 8 :stand-id 2 :rating 5}]]
        (sort (common-stands ratings 7 8)) => [1 4]))

(fact "Visitors without common stands have no common stands"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 9 :stand-id 6 :rating 5}]]
        (common-stands ratings 7 9) => []))

(fact "Rating of a visitor for a stand can be found"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 8 :stand-id 1 :rating 3}]]
        (rating-of ratings 7 1) => 5
        (rating-of ratings 8 1) => 3
        (rating-of ratings 7 2) => nil))

(fact "Visitors with average difference 1 have similarity 0.5"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 7 :stand-id 3 :rating 4}
                     {:visitor-id 7 :stand-id 4 :rating 2}
                     {:visitor-id 8 :stand-id 1 :rating 5}
                     {:visitor-id 8 :stand-id 3 :rating 3}
                     {:visitor-id 8 :stand-id 4 :rating 4}]]
        (similarity ratings 7 8) => 0.5))

(fact "Visitors with the same ratings have similarity 1"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 8 :stand-id 1 :rating 5}]]
        (similarity ratings 7 8) => 1.0))

(fact "Visitors with opposite ratings have small similarity"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 10 :stand-id 1 :rating 1}]]
        (similarity ratings 7 10) => 0.2))

(fact "Visitors without common stands have no similarity"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 9 :stand-id 6 :rating 5}]]
        (similarity ratings 7 9) => nil))

(fact "Rating is predicted from similar visitors"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 7 :stand-id 3 :rating 4}
                     {:visitor-id 7 :stand-id 4 :rating 2}
                     {:visitor-id 8 :stand-id 1 :rating 5}
                     {:visitor-id 8 :stand-id 3 :rating 3}
                     {:visitor-id 8 :stand-id 4 :rating 4}
                     {:visitor-id 8 :stand-id 2 :rating 5}
                     {:visitor-id 10 :stand-id 1 :rating 1}
                     {:visitor-id 10 :stand-id 2 :rating 1}]]
        (predict-rating ratings 7 2) => (roughly 3.857 0.01)))

(fact "Prediction is nil when nobody similar rated the stand"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 9 :stand-id 6 :rating 5}]]
        (predict-rating ratings 7 6) => nil))

(fact "Prediction is nil when nobody else rated the stand"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}]]
        (predict-rating ratings 7 2) => nil))