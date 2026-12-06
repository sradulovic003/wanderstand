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