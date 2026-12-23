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
