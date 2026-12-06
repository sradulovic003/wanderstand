(ns wanderstand.organizer-test
  (:require [midje.sweet :refer :all]
            [wanderstand.organizer :refer :all]
            [wanderstand.bazaar :refer :all]))

(fact "Organizer can accept an applicant"
      (let [bazaar (open-bazaar {:name "Beograd Bazar"
                                 :city "Beograd"
                                 :date "2026-12-01"
                                 :max-vendors 10})
            bazaar-with-applicant (apply-to-bazaar bazaar 1)
            result (accept-applicant bazaar-with-applicant 1)]
        (:accepted-vendors result) => [1]
        (:applicants result) => []))

(fact "Organizer can reject an applicant"
      (let [bazaar (open-bazaar {:name "Beograd Bazar"
                                 :city "Beograd"
                                 :date "2026-12-01"
                                 :max-vendors 10})
            bazaar-with-applicant (apply-to-bazaar bazaar 1)
            result (reject-applicant bazaar-with-applicant 1)]
        (:applicants result) => []))

(fact "Cannot accept vendor in closed bazaar"
      (let [bazaar (open-bazaar {:name "Beograd Bazar"
                                 :city "Beograd"
                                 :date "2026-12-01"
                                 :max-vendors 10})
            bazaar-with-applicant (apply-to-bazaar bazaar 1)
            closed-bazaar (close-bazaar bazaar-with-applicant)]
        (accept-applicant closed-bazaar 1) => (throws clojure.lang.ExceptionInfo "Bazaar is not open")))

(fact "Cannot accept vendor when bazaar is full"
      (let [bazaar (open-bazaar {:name "Beograd Bazar"
                                 :city "Beograd"
                                 :date "2026-12-01"
                                 :max-vendors 2})
            bazaar-with-one (apply-to-bazaar bazaar 1)
            bazaar-with-two (apply-to-bazaar bazaar-with-one 2)
            bazaar-accepted-1 (accept-applicant bazaar-with-two 1)
            bazaar-accepted-2 (accept-applicant bazaar-accepted-1 2)]
        (accept-applicant bazaar-accepted-2 3) => (throws clojure.lang.ExceptionInfo "Bazaar is full")))

(fact "Cannot accept vendor not in applicants list"
      (let [bazaar (open-bazaar {:name "Beograd Bazar"
                                 :city "Beograd"
                                 :date "2026-12-01"
                                 :max-vendors 10})]
        (accept-applicant bazaar 1) => (throws clojure.lang.ExceptionInfo "Vendor is not in the applicants list")))

(fact "Cannot reject vendor not in applicants list"
      (let [bazaar (open-bazaar {:name "Beograd Bazar"
                                 :city "Beograd"
                                 :date "2026-12-01"
                                 :max-vendors 10})]
        (reject-applicant bazaar 1) => (throws clojure.lang.ExceptionInfo "Vendor is not in the applicants list")))

(fact "Organizer who opened the bazaar is the owner"
      (let [user {:id 1 :username "Marko" :role :organizer}
            bazaar (open-bazaar {:organizer-id 1
                                 :name "Beograd Bazar"
                                 :city "Beograd"
                                 :date "2026-12-01"
                                 :max-vendors 10})]
        (check-owner user bazaar) => true))

(fact "Other organizer is not the owner"
      (let [user {:id 2 :username "Ana" :role :organizer}
            bazaar (open-bazaar {:organizer-id 1
                                 :name "Beograd Bazar"
                                 :city "Beograd"
                                 :date "2026-12-01"
                                 :max-vendors 10})]
        (check-owner user bazaar) => (throws clojure.lang.ExceptionInfo "User is not the organizer of this bazaar")))