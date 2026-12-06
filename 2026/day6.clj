(ns day6
  (:require clojure.set
            clojure.string))

(defn edge?
  "Returns whether a node is on the edge, given a set of nodes already 'removed'."
  [adj node visited]
  (let [connected (filter #(not (contains? visited %)) (adj node))]
    (< (count connected) 4)))

(defn find-centre
  "Returns the id of the node at the centre of the square."
  [adj rem visited]
  (cond
    (empty? rem) (println "failed")
    (= (count rem) 1) (first rem)
    :else (let [{centres false edges true} (group-by #(edge? adj % visited) rem)
          next-visited (clojure.set/union visited (into #{} edges))]
      (recur adj centres next-visited))))

(defn build-adj [adj line]
  (let [[node & conns] (re-seq #"\d+" line)
        n (Integer/parseInt node)
        cs (map Integer/parseInt conns)]
    (reduce (fn [a c]
              (-> (update a n #(conj (or % #{}) c))
              (update c #(conj (or % #{}) n))))
            adj cs)))

(defn walk-edge
  "Returns the next node along the edge from curr."
  [adj curr visited]
  (first (filter (fn [n] (and (<= (count (adj n)) 3)
                              (not (contains? visited n))))
                 (adj curr))))

(defn build-edge
  "Builds an arbitrary edge of the square from the grid."
  [adj]
  (let [corner (ffirst (filter #(= (count (second %)) 2) adj))]
    (loop [curr corner edge [corner]]
      (if (and (= (count (adj curr)) 2)
               (not= corner curr))
        edge
        (let [next (walk-edge adj curr (into #{} edge))]
          (recur next (conj edge next)))))))

(defn walk-frontier
  "Returns the node on the next row that's in the same column as n."
  [adj n visited]
  (first (filter (fn [c] (not (contains? visited c))) (adj n))))

(defn build-grid
  "Builds a grid given an edge to start from."
  [adj edge]
  (loop [i 0
         curr-edge edge
         grid [edge]
         visited (into #{} edge)]
    (if (= i (dec (count edge)))
      grid
      (let [new-edge (map #(walk-frontier adj % visited) curr-edge)
            new-visited (clojure.set/union visited (into #{} new-edge))]
        (recur (inc i) new-edge (conj grid new-edge) new-visited)))))

(defn print-grid [grid]
  (doseq [line grid]
    (println (clojure.string/join "\t" line))))

(def input (-> (slurp "input.txt") (clojure.string/split #"\n")))
(def adj (reduce build-adj {} input))

(def part-1 (find-centre adj (keys adj) #{}))

(time part-1)

;; For part 2, use this to get a grid that's easy to paste into a spreadsheet.
;; Then manually calculate the transforms required for the answer.
(print-grid (build-grid adj (build-edge adj)))
