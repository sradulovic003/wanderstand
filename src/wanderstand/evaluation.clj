(ns wanderstand.evaluation
  (:require [wanderstand.similarity :as similarity]
            [wanderstand.rating :as rating]))

(defn without-rating [ratings hidden]
  (filter (fn [r] (not (and (= (:visitor-id r) (:visitor-id hidden))
                            (= (:stand-id r) (:stand-id hidden)))))
          ratings))

(defn rating-errors [ratings hidden]
  (let [others (without-rating ratings hidden)
        ai-guess (similarity/predict-rating others (:visitor-id hidden) (:stand-id hidden))
        average-guess (rating/stand-average others (:stand-id hidden))]
    (if (or (nil? ai-guess) (nil? average-guess))
      nil
      {:ai-error (Math/abs (- ai-guess (:rating hidden)))
       :average-error (Math/abs (- average-guess (:rating hidden)))})))

(defn mean [values]
  (/ (reduce + values) (count values)))

(defn evaluate [ratings]
  (let [all-errors (map (fn [r] (rating-errors ratings r)) ratings)
        errors (filter (fn [e] (not (nil? e))) all-errors)]
    (if (empty? errors)
      {:tested-ratings 0 :ai-error nil :average-error nil}
      {:tested-ratings (count errors)
       :ai-error (mean (map (fn [e] (:ai-error e)) errors))
       :average-error (mean (map (fn [e] (:average-error e)) errors))})))
