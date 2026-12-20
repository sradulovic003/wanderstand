(ns wanderstand.user-test
  (:require [midje.sweet :refer :all]
            [wanderstand.user :refer :all]))

(fact "User with correct role passes check"
      (let [user {:id 1 :username "Marko" :role :organizer}]
        (check-role user :organizer) => true))

(fact "User with wrong role throws exception"
      (let [user {:id 2 :username "Ana" :role :vendor}]
        (check-role user :organizer) => (throws clojure.lang.ExceptionInfo "User does not have permission")))

(fact "Missing user throws exception"
      (check-role nil :organizer) => (throws clojure.lang.ExceptionInfo "User not found"))

(fact "User can access only own data"
      (check-same-user {:id 7 :role :visitor} 7) => true
      (check-same-user {:id 7 :role :visitor} 8) => (throws clojure.lang.ExceptionInfo "User can access only own data"))