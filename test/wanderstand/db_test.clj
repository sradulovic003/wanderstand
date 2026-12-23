(ns wanderstand.db-test
  (:require [midje.sweet :refer :all]
            [wanderstand.db :refer :all]))

(fact "Users can be read from database"
      (let [users (get-users)]
        (count users) => 14
        (:username (first users)) => "Marko"))

(fact "User can be found by id"
      (find-user 1) => {:id 1 :username "Marko" :role :organizer}
      (find-user 99) => nil)

(fact "Bazaar can be found by id with applications"
      (let [bazaar (find-bazaar 1)]
        (:name bazaar) => "Novogodisnji bazar"
        (:organizer-id bazaar) => 1
        (:status bazaar) => :open
        (:applicants bazaar) => [4]
        (:accepted-vendors bazaar) => [3]))

(fact "Missing bazaar returns nil"
      (find-bazaar 99) => nil)

(fact "Stand can be found by id"
      (let [stand (find-stand 1)]
        (:address stand) => "Knez Mihailova 15"
        (:category stand) => :jewelry
        (:from stand) => "09:00"
        (:to stand) => "18:00"))

(fact "Missing stand returns nil"
      (find-stand 99) => nil)

(fact "New bazaar can be saved and closed"
      (let [saved (insert-bazaar! {:organizer-id 1
                                   :name "Test bazar"
                                   :city "Beograd"
                                   :date "2026-12-30"
                                   :max-vendors 4})
            closed (update-bazaar-status! (:id saved) :closed)]
        (:name saved) => "Test bazar"
        (:status saved) => :open
        (:applicants saved) => []
        (:status closed) => :closed))

(fact "Vendor can apply, be accepted and be rejected"
      (let [bazaar (insert-bazaar! {:organizer-id 1
                                    :name "Test bazar"
                                    :city "Beograd"
                                    :date "2026-12-30"
                                    :max-vendors 4})
            id (:id bazaar)
            after-first-apply (insert-application! id 3)
            after-second-apply (insert-application! id 4)
            after-accept (accept-application! id 3)
            after-reject (delete-application! id 4)]
        (:applicants after-first-apply) => [3]
        (:applicants after-second-apply) => [3 4]
        (:accepted-vendors after-accept) => [3]
        (:applicants after-accept) => [4]
        (:applicants after-reject) => []
        (:accepted-vendors after-reject) => [3]))

(fact "New stand can be saved"
      (let [saved (insert-stand! {:vendor-id 5
                                  :address "Test adresa 1"
                                  :city "Beograd"
                                  :category :art
                                  :from "10:00"
                                  :to "15:00"})]
        (:address saved) => "Test adresa 1"
        (:category saved) => :art
        (:from saved) => "10:00"
        (find-stand (:id saved)) => saved))

(fact "All bazaars can be read from database"
      (let [bazaars (get-bazaars)
            first-bazaar (first bazaars)]
        (:name first-bazaar) => "Novogodisnji bazar"
        (:applicants first-bazaar) => [4]
        (:accepted-vendors first-bazaar) => [3]))

(fact "All stands can be read from database"
      (let [stands (get-stands)
            first-stand (first stands)]
        (:address first-stand) => "Knez Mihailova 15"
        (:category first-stand) => :jewelry
        (:from first-stand) => "09:00"))

(fact "Ratings are read with stand category, oldest first"
      (let [ratings (get-ratings)
            first-rating (first ratings)]
        (:visitor-id first-rating) => 7
        (:stand-id first-rating) => 1
        (:rating first-rating) => 5
        (:category first-rating) => :jewelry))

(fact "Favorite categories of a visitor can be read"
      (sort (get-favorite-categories 7)) => [:food :jewelry]
      (get-favorite-categories 1) => [])

(fact "Visitor can rate a stand and change the rating"
      (let [first-save (save-rating! 8 7 2)
            second-save (save-rating! 8 7 4)]
        (:rating first-save) => 2
        (:category first-save) => :food
        (:rating second-save) => 4
        (:rating (find-rating 8 7)) => 4))

(fact "Missing rating returns nil"
      (find-rating 7 2) => nil)

(fact "Visitor city is read from database"
      (find-visitor-city 7) => "Beograd"
      (find-visitor-city 9) => "Novi Sad"
      (find-visitor-city 1) => nil)

(fact "Visitor can add and remove a favorite category"
      (let [after-add (add-favorite-category! 10 :art)
            after-second-add (add-favorite-category! 10 :art)
            after-remove (remove-favorite-category! 10 :art)]
        (sort after-add) => [:art :ceramics :food]
        (sort after-second-add) => [:art :ceramics :food]
        (sort after-remove) => [:ceramics :food]))