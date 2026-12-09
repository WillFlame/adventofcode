(ns day9
  (:require clojure.string))

(def all-dirs [:up :down :left :right])

(defn dir-order [dir]
  (case dir
    :up 0
    :down 1
    :left 2
    :right 3))

(defn in? [coll item]
  (some #(= item %) coll))

(defn neighbour-pt [[r c] dir]
  (case dir
    :up    [(dec r) c]
    :down  [(inc r) c]
    :left  [r (dec c)]
    :right [r (inc c)]))

(defn in-bounds [grid [r c]]
  ;(println "in-bounds" r c (count grid) (count (first grid)))
  (and (< -1 r (count grid))
       (< -1 c (count (first grid)))))

(defn valid-conn [grid p dir]
  (let [n (neighbour-pt p dir)]
    (and (in-bounds grid n)
         (case (get-in grid n)
           \# false
           \. (do (println "should not happen") true)
           \| (or (= dir :up) (= dir :down))
           \- (or (= dir :left) (= dir :right))
           \F (or (= dir :left) (= dir :up))
           \7 (or (= dir :right) (= dir :up))
           \L (or (= dir :left) (= dir :down))
           \J (or (= dir :right) (= dir :down))))))

(defn is-known [grid p]
  ;(println "is-known" p (in-bounds grid p) (not= (get-in grid p) \.))
  (or (not (in-bounds grid p))
      (not= (get-in grid p) \.)))

(defn id-trace [adj]
  ;(println "id-trace" adj)
  (assert (= (count adj) 2))
  (case (sort-by dir-order adj)
      [:up :down] \|
      [:left :right] \-
      [:up :left] \J
      [:up :right] \L
      [:down :left] \7
      [:down :right] \F))

(defn guess-trace [grid p]
  (let [known-adj (filter #(is-known grid (neighbour-pt p %)) all-dirs)
        known-conns (filter (fn [dir] (valid-conn grid p dir)) known-adj)]
    ;(println "guess-trace" p known-adj known-conns)
    (cond
      (= (count known-conns) 2) (id-trace known-conns)
      (and (= (count known-adj) 2)
           (empty? known-conns)) (id-trace (filter #(not (in? known-adj %)) all-dirs))
      (and (= (count known-adj) 3)
           (= (count known-conns) 1)) (id-trace (into [] (concat (filter #(not (in? known-adj %)) all-dirs) known-conns)))
      :else nil)))

(defn guess-traces-once [grid]
  (let [all-pts (for [r (range (count grid)) c (range (count (first grid)))] [r c])]
    (reduce (fn [[m a] [r c]]
              (if (= (get-in a [r c]) \.)
                (if-let [trace (guess-trace a [r c])]
                  [true (assoc-in a [r c] trace)]
                  [m a])
                [m a])) [false grid] all-pts)))

(defn guess-traces [grid]
  (let [[modified new-grid] (guess-traces-once grid)]
    (if modified
      (guess-traces new-grid)
      grid)))

(defn trace-print-time [trace]
  (case trace
    \. 0
    \# 0
    \| 2
    \- 3
    \F 5
    \7 7
    \L 11
    \J 13))

(defn pos-factor [r c]
  (+ r (* 1000 c) 1))

(defn grid-print-time [grid]
  (let [all-pts (for [r (range (count grid)) c (range (count (first grid)))] [r c])]
    (reduce (fn [a [r c]]
              (+ a (* (pos-factor r c) (trace-print-time (get-in grid [r c])))))
            0 all-pts)))

(def input (-> (slurp "input.txt") (clojure.string/split #"\n")))

(def grid (mapv #(into [] (seq %)) input))
