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

(fact "Stand that closes earlier is visited first"
      (let [stands [{:id 1 :from "10:00" :to "12:00"}
                    {:id 2 :from "10:00" :to "10:30"}]
            plan (plan-walk stands "10:00" "11:00")]
        (map (fn [visit] (:id (:stand visit))) plan) => [2 1]
        (map (fn [visit] (:time visit)) plan) => ["10:00" "10:30"]))

(fact "Stand is visited once and only while open"
      (let [stands [{:id 1 :from "10:00" :to "12:00"}
                    {:id 3 :from "10:30" :to "11:00"}]
            plan (plan-walk stands "10:00" "11:30")]
        (map (fn [visit] (:id (:stand visit))) plan) => [1 3]))

(fact "Walk needs start and end, and must end after it starts"
      (valid-walk-times? "10:00" "12:00") => true
      (valid-walk-times? nil "12:00") => (throws clojure.lang.ExceptionInfo "From and to are required")
      (valid-walk-times? "12:00" "10:00") => (throws clojure.lang.ExceptionInfo "Walk must end after it starts"))