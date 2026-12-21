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

(defn visit-times [from to]
  (let [start (time-to-minutes from)
        end (time-to-minutes to)]
    (range start (+ (- end visit-minutes) 1) visit-minutes)))

(defn in-plan? [plan stand]
  (some (fn [visit] (= (:id (:stand visit)) (:id stand))) plan))

(defn next-stand [stands plan start]
  (let [not-visited (filter (fn [s] (not (in-plan? plan s))) stands)
        open (filter (fn [s] (open-during-visit? s start)) not-visited)
        sorted (sort-by (fn [s] (time-to-minutes (:to s))) open)]
    (first sorted)))

(defn plan-walk [stands from to]
  (reduce (fn [plan start]
            (let [stand (next-stand stands plan start)]
              (if (nil? stand)
                plan
                (conj plan {:time (minutes-to-time start) :stand stand}))))
          []
          (visit-times from to)))

(defn valid-walk-times? [from to]
  (cond
    (or (nil? from) (nil? to)) (throw (ex-info "From and to are required" {:type :validation-error}))
    (>= (time-to-minutes from) (time-to-minutes to)) (throw (ex-info "Walk must end after it starts" {:type :validation-error}))
    :else true))