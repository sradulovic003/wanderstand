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
