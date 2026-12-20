(ns wanderstand.db
  (:require [next.jdbc :as jdbc]
            [clojure.set :as set]))

(def db-spec
  {:dbtype "mysql"
   :dbname "wanderstand"
   :host "localhost"
   :port 3306
   :user "root"
   :password ""})

(defn format-user [row]
  (let [user (set/rename-keys row {:users/user_id :id
                                   :users/username :username
                                   :users/role :role})]
    (assoc user :role (keyword (:role user)))))

(defn get-users []
  (let [rows (jdbc/execute! db-spec ["SELECT * FROM users"])]
    (map format-user rows)))

(defn find-user [id]
  (let [row (jdbc/execute-one! db-spec ["SELECT * FROM users WHERE user_id = ?" id])]
    (if (nil? row)
      nil
      (format-user row))))

(defn format-bazaar [row]
  (let [bazaar (set/rename-keys row {:bazaars/bazaar_id :id
                                     :bazaars/organizer_id :organizer-id
                                     :bazaars/name :name
                                     :bazaars/city :city
                                     :bazaars/date :date
                                     :bazaars/max_vendors :max-vendors
                                     :bazaars/status :status})]
    (assoc bazaar
           :date (str (:date bazaar))
           :status (keyword (:status bazaar)))))

(defn get-vendor-ids [bazaar-id status]
  (let [rows (jdbc/execute! db-spec ["SELECT vendor_id FROM applications WHERE bazaar_id = ? AND status = ?" bazaar-id status])]
    (vec (map :applications/vendor_id rows))))

(defn add-applications [bazaar]
  (assoc bazaar
         :applicants (get-vendor-ids (:id bazaar) "applied")
         :accepted-vendors (get-vendor-ids (:id bazaar) "accepted")))

(defn find-bazaar [id]
  (let [row (jdbc/execute-one! db-spec ["SELECT * FROM bazaars WHERE bazaar_id = ?" id])]
    (if (nil? row)
      nil
      (add-applications (format-bazaar row)))))

(defn get-bazaars []
  (let [rows (jdbc/execute! db-spec ["SELECT * FROM bazaars"])]
    (map (fn [row] (add-applications (format-bazaar row))) rows)))

(defn insert-bazaar! [bazaar]
  (let [result (jdbc/execute-one! db-spec
                                  ["INSERT INTO bazaars (organizer_id, name, city, date, max_vendors) VALUES (?, ?, ?, ?, ?)"
                                   (:organizer-id bazaar) (:name bazaar) (:city bazaar) (:date bazaar) (:max-vendors bazaar)]
                                  {:return-keys true})]
    (find-bazaar (:GENERATED_KEY result))))

(defn update-bazaar-status! [id status]
  (jdbc/execute-one! db-spec ["UPDATE bazaars SET status = ? WHERE bazaar_id = ?" (name status) id])
  (find-bazaar id))

(defn insert-application! [bazaar-id vendor-id]
  (jdbc/execute-one! db-spec ["INSERT INTO applications (bazaar_id, vendor_id) VALUES (?, ?)" bazaar-id vendor-id])
  (find-bazaar bazaar-id))

(defn accept-application! [bazaar-id vendor-id]
  (jdbc/execute-one! db-spec ["UPDATE applications SET status = 'accepted' WHERE bazaar_id = ? AND vendor_id = ?" bazaar-id vendor-id])
  (find-bazaar bazaar-id))

(defn delete-application! [bazaar-id vendor-id]
  (jdbc/execute-one! db-spec ["DELETE FROM applications WHERE bazaar_id = ? AND vendor_id = ?" bazaar-id vendor-id])
  (find-bazaar bazaar-id))

(defn format-stand [row]
  (let [stand (set/rename-keys row {:stands/stand_id :id
                                    :stands/vendor_id :vendor-id
                                    :stands/address :address
                                    :stands/city :city
                                    :stands/category :category
                                    :stands/from_time :from
                                    :stands/to_time :to})]
    (assoc stand
           :category (keyword (:category stand))
           :from (subs (str (:from stand)) 0 5)
           :to (subs (str (:to stand)) 0 5))))

(defn get-stands []
  (let [rows (jdbc/execute! db-spec ["SELECT * FROM stands"])]
    (map format-stand rows)))

(defn find-stand [id]
  (let [row (jdbc/execute-one! db-spec ["SELECT * FROM stands WHERE stand_id = ?" id])]
    (if (nil? row)
      nil
      (format-stand row))))

(defn insert-stand! [stand]
  (let [result (jdbc/execute-one! db-spec
                                  ["INSERT INTO stands (vendor_id, address, city, category, from_time, to_time) VALUES (?, ?, ?, ?, ?, ?)"
                                   (:vendor-id stand) (:address stand) (:city stand) (name (:category stand)) (:from stand) (:to stand)]
                                  {:return-keys true})]
    (find-stand (:GENERATED_KEY result))))

(defn format-rating [row]
  (let [rating (set/rename-keys row {:ratings/visitor_id :visitor-id
                                     :ratings/stand_id :stand-id
                                     :ratings/rating :rating
                                     :ratings/rated_at :rated-at
                                     :stands/category :category})]
    (assoc rating
           :category (keyword (:category rating))
           :rated-at (str (:rated-at rating)))))

(defn get-ratings []
  (let [rows (jdbc/execute! db-spec ["SELECT ratings.visitor_id, ratings.stand_id, ratings.rating, ratings.rated_at, stands.category FROM ratings JOIN stands ON ratings.stand_id = stands.stand_id ORDER BY ratings.rated_at"])]
    (map format-rating rows)))

(defn get-favorite-categories [visitor-id]
  (let [rows (jdbc/execute! db-spec ["SELECT category FROM visitor_categories WHERE visitor_id = ?" visitor-id])]
    (vec (map (fn [row] (keyword (:visitor_categories/category row))) rows))))

(defn find-rating [visitor-id stand-id]
  (let [row (jdbc/execute-one! db-spec ["SELECT ratings.visitor_id, ratings.stand_id, ratings.rating, ratings.rated_at, stands.category FROM ratings JOIN stands ON ratings.stand_id = stands.stand_id WHERE ratings.visitor_id = ? AND ratings.stand_id = ?" visitor-id stand-id])]
    (if (nil? row)
      nil
      (format-rating row))))

(defn save-rating! [visitor-id stand-id rating]
  (jdbc/execute-one! db-spec ["INSERT INTO ratings (visitor_id, stand_id, rating, rated_at) VALUES (?, ?, ?, NOW()) ON DUPLICATE KEY UPDATE rating = ?, rated_at = NOW()" visitor-id stand-id rating rating])
  (find-rating visitor-id stand-id))

(defn find-visitor-city [visitor-id]
  (let [row (jdbc/execute-one! db-spec ["SELECT city FROM visitors WHERE user_id = ?" visitor-id])]
    (:visitors/city row)))

(defn add-favorite-category! [visitor-id category]
  (jdbc/execute-one! db-spec ["INSERT IGNORE INTO visitor_categories (visitor_id, category) VALUES (?, ?)" visitor-id (name category)])
  (get-favorite-categories visitor-id))

(defn remove-favorite-category! [visitor-id category]
  (jdbc/execute-one! db-spec ["DELETE FROM visitor_categories WHERE visitor_id = ? AND category = ?" visitor-id (name category)])
  (get-favorite-categories visitor-id))
