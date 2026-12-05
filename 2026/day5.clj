(ns day5
  (:require clojure.string
            clojure.set))

;; Returns the list of numbers formed by pressing all the buttons.
;; Hardcoded since it's too hard to parse the input.
(defn press-button [num]
  (hash-set
   (-> (str num)
       (clojure.string/replace \0 \3)
       Integer/parseInt)
   (quot num 2)
   (+ (* num 10) 9)
   (quot num 10)
   (-> (format "%o" num)
       Integer/parseInt)
   (* num 5)
   (-> (str num)
       (clojure.string/replace \1 \9)
       Integer/parseInt)
   (+ (* num 10) 4)
   (* num 7)))

;; Returns the list of numbers <= 9999 formed by pressing all the buttons.
;; Note that it doesn't return the original number if the button did nothing.
(defn press-button-2 [num]
  (->> (press-button num)
       (filter #(<= % 9999))
       (into #{})))

(defn part1 []
  (loop [i 0 nums (list 0)]
    (if (= i 3) (reduce + nums)
        (let [new-nums (mapcat press-button nums)]
          (recur (inc i) new-nums)))))

;; To improve the runtime, only press buttons on numbers we haven't pressed yet.
(defn part2 []
  (loop [nums #{0} visited #{0}]
    (let [all-nums (->> (map press-button-2 nums)
                        (reduce clojure.set/union))
          new-nums (clojure.set/difference all-nums visited)]
      (if (empty? new-nums)
        (reduce + visited)
        (recur new-nums (into visited new-nums))))))

(time (do (println (part1))
          (println (part2))))
