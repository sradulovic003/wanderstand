(ns wanderstand.user)

(defn check-role [user role]
  (cond
    (nil? user) (throw (ex-info "User not found" {:type :not-found-error}))
    (not= (:role user) role) (throw (ex-info "User does not have permission" {:type :forbidden-error}))
    :else true))