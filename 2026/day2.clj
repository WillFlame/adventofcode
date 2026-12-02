(ns day2 (:gen-class)
    (:require clojure.string))

(defn index-colour [c]
  (clojure.string/index-of "roygbv" c))

(defn advance-to [curr next]
  (let [curr-pos (index-colour curr)
        next-pos (index-colour next)
        dist (+ next-pos (- curr-pos) 6)]
    (if (> dist 6)
      (- dist 6)
      dist)))

(defn part-1 [input]
  (let [chars (seq input)
        [_ dist] (reduce (fn [[last-pos sum] c]
                           (let [dist (advance-to last-pos c)]
                             [c (+ sum dist)]))
                         [\r 0] chars)]
    dist))

(defn part-2 [input]
  (let [chars (seq input)
        freqs (frequencies chars)
        new-str (->> (seq "rvbgyo")
                     (map (fn [c] (repeat (get freqs c 0) c)))
                     flatten
                     (apply str))]
    (part-1 new-str)))

(let [input (butlast (slurp "input.txt"))]
  (println (part-1 input))
  (println (part-2 input)))
