(ns wanderstand.similarity)

(defn visitor-ratings [ratings visitor-id]
  (filter (fn [r] (= (:visitor-id r) visitor-id)) ratings))

(defn common-stands [ratings visitor-a visitor-b]
  (let [stands-a (map (fn [r] (:stand-id r)) (visitor-ratings ratings visitor-a))
        stands-b (map (fn [r] (:stand-id r)) (visitor-ratings ratings visitor-b))]
    (filter (fn [stand-id] (some (fn [s] (= s stand-id)) stands-b)) stands-a)))

(defn rating-of [ratings visitor-id stand-id]
  (let [found (first (filter (fn [r] (and (= (:visitor-id r) visitor-id)
                                          (= (:stand-id r) stand-id)))
                             ratings))]
    (:rating found)))

(defn similarity [ratings visitor-a visitor-b]
  (let [common (common-stands ratings visitor-a visitor-b)
        differences (map (fn [stand-id]
                           (Math/abs (- (rating-of ratings visitor-a stand-id)
                                        (rating-of ratings visitor-b stand-id))))
                         common)]
    (if (empty? common)
      nil
      (let [average-difference (/ (reduce + differences) (count differences))]
        (double (/ 1 (+ 1 average-difference)))))))
