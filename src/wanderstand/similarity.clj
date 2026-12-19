(ns wanderstand.similarity)

(defn visitor-ratings [ratings visitor-id]
  (filter (fn [r] (= (:visitor-id r) visitor-id)) ratings))

(defn common-stands [ratings visitor-a visitor-b]
  (let [stands-a (map (fn [r] (:stand-id r)) (visitor-ratings ratings visitor-a))
        stands-b (map (fn [r] (:stand-id r)) (visitor-ratings ratings visitor-b))]
    (filter (fn [stand-id] (some (fn [s] (= s stand-id)) stands-b)) stands-a)))
