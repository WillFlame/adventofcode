(defn part-1 [input]
  (let [freqs (frequencies input)
        sorted (sort-by second > freqs)]
    (->> (take 3 sorted)
         (map first)
         (apply *))))

(defn part-2 [input]
  (let [freqs (frequencies input)
        sorted (sort-by second freqs)]
    (->> (take 3 sorted)
         (map first)
         (apply *))))

(let [input (-> (slurp "input.txt") (clojure.string/split #"\n"))
      nums (map Integer/parseInt input)]
  (println (part-1 nums))
  (println (part-2 nums)))
