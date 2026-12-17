(ns wanderstand.api-test
  (:require [midje.sweet :refer :all]
            [wanderstand.api :refer :all]
            [wanderstand.db :as db]))

(fact "Get bazaar returns 200 when bazaar exists"
      (get-bazaar-handler {:path-params {:id "1"}}) => (contains {:status 200})
      (provided
        (db/find-bazaar 1) => {:id 1 :name "Test bazar"}))

(fact "Get bazaar returns 404 when bazaar does not exist"
      (get-bazaar-handler {:path-params {:id "99"}}) => (contains {:status 404})
      (provided
        (db/find-bazaar 99) => nil))