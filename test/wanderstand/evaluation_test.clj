(ns wanderstand.evaluation-test
  (:require [midje.sweet :refer :all]
            [wanderstand.evaluation :refer :all]))

(def test-ratings
  [{:visitor-id 7 :stand-id 1 :rating 5}
   {:visitor-id 8 :stand-id 1 :rating 5}
   {:visitor-id 7 :stand-id 2 :rating 4}
   {:visitor-id 8 :stand-id 2 :rating 4}
   {:visitor-id 9 :stand-id 2 :rating 1}])

(fact "Hidden rating is guessed by similar visitors and by stand average"
      (rating-errors test-ratings {:visitor-id 7 :stand-id 2 :rating 4})
      => {:ai-error 0.0 :average-error 1.5})

(fact "Rating that cannot be guessed is skipped"
      (rating-errors test-ratings {:visitor-id 9 :stand-id 2 :rating 1}) => nil)

(fact "Evaluation compares average errors of AI and stand average"
      (evaluate test-ratings) => {:tested-ratings 4 :ai-error 0.0 :average-error 0.75})

(fact "Evaluation without ratings has nothing to test"
      (evaluate []) => {:tested-ratings 0 :ai-error nil :average-error nil})
