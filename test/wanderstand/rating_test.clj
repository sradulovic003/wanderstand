(ns wanderstand.rating-test
  (:require [midje.sweet :refer :all]
            [wanderstand.rating :refer :all]))

(fact "Rating between 1 and 5 is valid"
      (valid-rating? 1) => true
      (valid-rating? 5) => true)

(fact "Invalid rating throws exception"
      (valid-rating? nil) => (throws clojure.lang.ExceptionInfo "Rating is required")
      (valid-rating? "5") => (throws clojure.lang.ExceptionInfo "Rating must be a number")
      (valid-rating? 0) => (throws clojure.lang.ExceptionInfo "Rating must be between 1 and 5")
      (valid-rating? 6) => (throws clojure.lang.ExceptionInfo "Rating must be between 1 and 5"))

(fact "Stand average is calculated from its ratings"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}
                     {:visitor-id 8 :stand-id 1 :rating 2}
                     {:visitor-id 7 :stand-id 2 :rating 4}]]
        (stand-average ratings 1) => 3.5
        (stand-average ratings 2) => 4.0))

(fact "Stand without ratings has no average"
      (let [ratings [{:visitor-id 7 :stand-id 1 :rating 5}]]
        (stand-average ratings 3) => nil))