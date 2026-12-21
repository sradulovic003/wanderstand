(ns wanderstand.wander-test
  (:require [midje.sweet :refer :all]
            [wanderstand.wander :refer :all]))

(fact "Time is converted to minutes and back"
      (time-to-minutes "09:05") => 545
      (minutes-to-time 545) => "09:05")

(fact "Stand must be open during the whole visit"
      (let [stand {:from "10:30" :to "11:00"}]
        (open-during-visit? stand 630) => true
        (open-during-visit? stand 600) => false
        (open-during-visit? stand 645) => false))