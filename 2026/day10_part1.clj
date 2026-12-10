(ns day10
  (:require clojure.string
            clojure.set))

(defn queue [] clojure.lang.PersistentQueue/EMPTY)

(defn in? [coll item]
  (some #(= % item) coll))

(defn in-bounds [grid [r c]]
  (and (< -1 r (count grid))
       (< -1 c (count (grid r)))))

(defn get-neighbours [grid [r c]]
  (filter (fn [p]
            (and (in-bounds grid p)
                 (not= (get-in grid p) \#)))
          [[(dec r) c]
           [(inc r) c]
           [r (dec c)]
           [r (inc c)]]))

(defn path-len [grid start goals]
  (loop [to-visit (conj (queue) [start 0])
         visited #{start}]
    (if (empty? to-visit)
      (throw (Exception. (str "failed to find path from " start)))
      (let [[curr len] (peek to-visit)]
        (if (in? goals curr)
          len
          (let [neighbours (->> (get-neighbours grid curr)
                                (filter #(not (contains? visited %)))
                                (map #(vector % (inc len))))
                new-visited (clojure.set/union visited (into #{} (map first neighbours)))
                new-to-visit (reduce conj (pop to-visit) neighbours)]
            (recur new-to-visit new-visited)
            ))))))

(defn find-all-grid [grid ch]
  (let [all-pts (for [r (range (count grid)) c (range (count (grid r)))] [r c])]
    (filter #(= (get-in grid %) ch) all-pts)))

(def regions (let [parts (-> (slurp "input.txt")
                          (clojure.string/split #"\n\n"))]
            (mapv (fn [s] (mapv #(into [] (seq %)) (clojure.string/split s #"\n"))) parts)))

(defn min-inst [region]
  (let [robots (find-all-grid region \@)
        shelters (find-all-grid region \S)]
    (reduce + (map #(path-len region % shelters) robots))))

(defn part-1 []
  (reduce * (map min-inst regions)))
