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

(fact "Organizer can open a bazaar"
      (open-bazaar-handler {:body-params {:user-id 1
                                          :name "Test bazar"
                                          :city "Beograd"
                                          :date "2027-01-10"
                                          :max-vendors 5}}) => (contains {:status 201})
      (provided
        (db/find-user 1) => {:id 1 :username "Marko" :role :organizer}
        (db/insert-bazaar! anything) => {:id 10 :name "Test bazar"}))

(fact "Vendor cannot open a bazaar"
      (open-bazaar-handler {:body-params {:user-id 3
                                          :name "Test bazar"
                                          :city "Beograd"
                                          :date "2027-01-10"
                                          :max-vendors 5}}) => (contains {:status 403})
      (provided
        (db/find-user 3) => {:id 3 :username "Ana" :role :vendor}))

(fact "Bazaar without name returns 400"
      (open-bazaar-handler {:body-params {:user-id 1
                                          :name ""
                                          :city "Beograd"
                                          :date "2027-01-10"
                                          :max-vendors 5}}) => (contains {:status 400})
      (provided
        (db/find-user 1) => {:id 1 :username "Marko" :role :organizer}))

(fact "Organizer can close own bazaar"
      (close-bazaar-handler {:path-params {:id "5"}
                             :body-params {:user-id 1}}) => (contains {:status 200})
      (provided
        (db/find-user 1) => {:id 1 :username "Marko" :role :organizer}
        (db/find-bazaar 5) => {:id 5 :organizer-id 1 :status :open}
        (db/update-bazaar-status! 5 :closed) => {:id 5 :organizer-id 1 :status :closed}))

(fact "Organizer cannot close other organizer's bazaar"
      (close-bazaar-handler {:path-params {:id "5"}
                             :body-params {:user-id 2}}) => (contains {:status 403})
      (provided
        (db/find-user 2) => {:id 2 :username "Jelena" :role :organizer}
        (db/find-bazaar 5) => {:id 5 :organizer-id 1 :status :open}))

(fact "Vendor can apply to a bazaar"
      (apply-handler {:path-params {:id "2"}
                      :body-params {:user-id 3}}) => (contains {:status 201})
      (provided
        (db/find-user 3) => {:id 3 :username "Ana" :role :vendor}
        (db/find-bazaar 2) => {:id 2 :organizer-id 1 :status :open :max-vendors 5
                               :applicants [] :accepted-vendors []}
        (db/insert-application! 2 3) => {:id 2 :applicants [3] :accepted-vendors []}))

(fact "Organizer cannot apply to a bazaar"
      (apply-handler {:path-params {:id "2"}
                      :body-params {:user-id 1}}) => (contains {:status 403})
      (provided
        (db/find-user 1) => {:id 1 :username "Marko" :role :organizer}))

(fact "Organizer can accept an applicant"
      (accept-handler {:path-params {:id "2"}
                       :body-params {:user-id 1 :vendor-id 3}}) => (contains {:status 200})
      (provided
        (db/find-user 1) => {:id 1 :username "Marko" :role :organizer}
        (db/find-bazaar 2) => {:id 2 :organizer-id 1 :status :open :max-vendors 5
                               :applicants [3] :accepted-vendors []}
        (db/accept-application! 2 3) => {:id 2 :applicants [] :accepted-vendors [3]}))

(fact "Stands can be filtered by city"
      (get-stands-handler {:query-params {"city" "Beograd"}})
      => {:status 200
          :body [{:id 1 :city "Beograd" :category :jewelry}]}
      (provided
        (db/get-stands) => [{:id 1 :city "Beograd" :category :jewelry}
                            {:id 5 :city "Novi Sad" :category :ceramics}]))

(fact "Vendor can add a stand"
      (post-stand-handler {:body-params {:user-id 3
                                         :address "Cara Lazara 4"
                                         :city "Novi Sad"
                                         :category "jewelry"
                                         :from "11:00"
                                         :to "19:00"}}) => (contains {:status 201})
      (provided
        (db/find-user 3) => {:id 3 :username "Ana" :role :vendor}
        (db/insert-stand! anything) => {:id 10 :vendor-id 3 :address "Cara Lazara 4"}))

(fact "Organizer cannot add a stand"
      (post-stand-handler {:body-params {:user-id 1
                                         :address "Cara Lazara 4"
                                         :city "Novi Sad"
                                         :category "jewelry"
                                         :from "11:00"
                                         :to "19:00"}}) => (contains {:status 403})
      (provided
        (db/find-user 1) => {:id 1 :username "Marko" :role :organizer}))

(fact "Get stand returns 404 when stand does not exist"
      (get-stand-handler {:path-params {:id "99"}}) => (contains {:status 404})
      (provided
        (db/find-stand 99) => nil))

(fact "Organizer can reject an applicant"
      (reject-handler {:path-params {:id "2"}
                       :body-params {:user-id 1 :vendor-id 3}}) => (contains {:status 200})
      (provided
        (db/find-user 1) => {:id 1 :username "Marko" :role :organizer}
        (db/find-bazaar 2) => {:id 2 :organizer-id 1 :status :open :max-vendors 5
                               :applicants [3] :accepted-vendors []}
        (db/delete-application! 2 3) => {:id 2 :applicants [] :accepted-vendors []}))

(fact "Visitor can rate a stand"
      (rate-stand-handler {:path-params {:id "2"}
                           :body-params {:user-id 7 :rating 5}}) => (contains {:status 200})
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}
        (db/find-stand 2) => {:id 2 :category :jewelry}
        (db/save-rating! 7 2 5) => {:visitor-id 7 :stand-id 2 :rating 5}))

(fact "Vendor cannot rate a stand"
      (rate-stand-handler {:path-params {:id "2"}
                           :body-params {:user-id 3 :rating 5}}) => (contains {:status 403})
      (provided
        (db/find-user 3) => {:id 3 :username "Ana" :role :vendor}))

(fact "Rating out of range returns 400"
      (rate-stand-handler {:path-params {:id "2"}
                           :body-params {:user-id 7 :rating 7}}) => (contains {:status 400})
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}
        (db/find-stand 2) => {:id 2 :category :jewelry}))

(fact "Visitor can add a favorite category"
      (add-favorite-category-handler {:path-params {:id "7" :category "art"}
                                      :body-params {:user-id 7}}) => (contains {:status 200})
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}
        (db/add-favorite-category! 7 :art) => [:jewelry :food :art]))

(fact "Visitor can remove a favorite category"
      (remove-favorite-category-handler {:path-params {:id "7" :category "food"}
                                         :body-params {:user-id 7}}) => (contains {:status 200})
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}
        (db/remove-favorite-category! 7 :food) => [:jewelry]))

(fact "Visitor cannot change favorite categories of another visitor"
      (add-favorite-category-handler {:path-params {:id "8" :category "art"}
                                      :body-params {:user-id 7}}) => (contains {:status 403})
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}))

(fact "Vendor cannot have favorite categories"
      (add-favorite-category-handler {:path-params {:id "3" :category "art"}
                                      :body-params {:user-id 3}}) => (contains {:status 403})
      (provided
        (db/find-user 3) => {:id 3 :username "Ana" :role :vendor}))

(fact "Visitor gets recommendations with a reason sentence"
      (:reason (first (:body (get-recommendations-handler {:path-params {:id "7"}
                                                           :query-params {"user-id" "7"}}))))
      => "Luka has similar taste and rated this stand 5"
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}
        (db/get-ratings) => [{:visitor-id 7 :stand-id 1 :rating 5}
                             {:visitor-id 8 :stand-id 1 :rating 5}
                             {:visitor-id 8 :stand-id 2 :rating 5}]
        (db/get-stands) => [{:id 1 :city "Beograd" :category :jewelry}
                            {:id 2 :city "Beograd" :category :jewelry}]
        (db/find-visitor-city 7) => "Beograd"
        (db/get-favorite-categories 7) => []
        (db/find-user 8) => {:id 8 :username "Luka" :role :visitor}))

(fact "Visitor cannot see recommendations of another visitor"
      (get-recommendations-handler {:path-params {:id "8"}
                                    :query-params {"user-id" "7"}}) => (contains {:status 403})
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}))

(fact "Recommendations without user id return 404"
      (get-recommendations-handler {:path-params {:id "7"}
                                    :query-params {}}) => (contains {:status 404}))

(fact "Visitor gets a walk plan with visit times"
      (:time (first (:body (get-walk-handler {:path-params {:id "7"}
                                              :query-params {"user-id" "7" "from" "10:00" "to" "11:00"}}))))
      => "10:00"
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}
        (db/get-ratings) => [{:visitor-id 7 :stand-id 1 :rating 5}
                             {:visitor-id 8 :stand-id 1 :rating 5}
                             {:visitor-id 8 :stand-id 2 :rating 5}]
        (db/get-stands) => [{:id 1 :city "Beograd" :category :jewelry :from "09:00" :to "18:00"}
                            {:id 2 :city "Beograd" :category :jewelry :from "09:00" :to "18:00"}]
        (db/find-visitor-city 7) => "Beograd"
        (db/get-favorite-categories 7) => []
        (db/find-user 8) => {:id 8 :username "Luka" :role :visitor}))

(fact "Walk without start or end time returns 400"
      (get-walk-handler {:path-params {:id "7"}
                         :query-params {"user-id" "7" "to" "11:00"}}) => (contains {:status 400})
      (provided
        (db/find-user 7) => {:id 7 :username "Sara" :role :visitor}))

(fact "Evaluation route returns accuracy of predictions"
      (:body (get-evaluation-handler {}))
      => {:tested-ratings 4 :ai-error 0.0 :average-error 0.75}
      (provided
        (db/get-ratings) => [{:visitor-id 7 :stand-id 1 :rating 5}
                             {:visitor-id 8 :stand-id 1 :rating 5}
                             {:visitor-id 7 :stand-id 2 :rating 4}
                             {:visitor-id 8 :stand-id 2 :rating 4}
                             {:visitor-id 9 :stand-id 2 :rating 1}]))