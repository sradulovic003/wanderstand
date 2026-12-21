(ns wanderstand.wander)

(def visit-minutes 30)

(defn time-to-minutes [time]
  (let [hours (parse-long (subs time 0 2))
        minutes (parse-long (subs time 3 5))]
    (+ (* hours 60) minutes)))

(defn minutes-to-time [minutes]
  (format "%02d:%02d" (quot minutes 60) (mod minutes 60)))

(defn open-during-visit? [stand start]
  (and (<= (time-to-minutes (:from stand)) start)
       (<= (+ start visit-minutes) (time-to-minutes (:to stand)))))