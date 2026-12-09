(ns day9
  (:require clojure.string
            clojure.set))

(def all-dirs [:up :down :left :right])

(def all-chars (seq "|-F7JL"))

(defn char-dirs [c]
  (case c
    \| [:up :down]
    \- [:left :right]
    \F [:down :right]
    \7 [:down :left]
    \J [:up :left]
    \L [:up :right]))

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
  (and (< -1 r (count grid))
       (< -1 c (count (first grid)))))

(defn valid-conn
  "Returns true if a valid connection exists from p to the direction given."
  [grid p dir]
  (let [n (neighbour-pt p dir)]
    (and (in-bounds grid n)
         (case (get-in grid n)
           \# false
           \. true
           \| (or (= dir :up) (= dir :down))
           \- (or (= dir :left) (= dir :right))
           \F (or (= dir :left) (= dir :up))
           \7 (or (= dir :right) (= dir :up))
           \L (or (= dir :left) (= dir :down))
           \J (or (= dir :right) (= dir :down))))))

(defn is-known
  "Returns true if the point is 'known': either out of bounds or not '.'."
  [grid p]
  (or (not (in-bounds grid p))
      (not= (get-in grid p) \.)))

(defn id-trace
  "Given two directions, returns the trace connecting them."
  [adj]
  (assert (= (count adj) 2))
  (case (sort-by dir-order adj)
      [:up :down] \|
      [:left :right] \-
      [:up :left] \J
      [:up :right] \L
      [:down :left] \7
      [:down :right] \F))

(defn deduce-trace
  "Deduces what trace should go at the point, based on surrounding information."
  [grid p]
  (let [known-adj (filter #(is-known grid (neighbour-pt p %)) all-dirs)
        known-conns (filter (fn [dir] (valid-conn grid p dir)) known-adj)]
    (cond
      ;; 2 adjacent connections, must be connecting these two
      (= (count known-conns) 2) (id-trace known-conns)
      ;; 2 known adjacent, but both are out of bounds/walls, so must be connecting the other two
      (and (= (count known-adj) 2)
           (empty? known-conns)) (id-trace (filter #(not (in? known-adj %)) all-dirs))
      ;; 3 known adjacent with 1 out of bounds/wall, so must be connecting the other two adjacent
      (and (= (count known-adj) 3)
           (= (count known-conns) 1)) (id-trace (into [] (concat (filter #(not (in? known-adj %)) all-dirs) known-conns)))
      ;; Not enough information
      :else nil)))

(defn deduce-traces-once
  "Returns the grid with all traces deduced once."
  [grid]
  (let [all-pts (for [r (range (count grid)) c (range (count (first grid)))] [r c])]
    (reduce (fn [[m a] [r c]]
              (if (= (get-in a [r c]) \.)
                (if-let [trace (deduce-trace a [r c])]
                  [true (assoc-in a [r c] trace)]
                  [m a])
                [m a])) [false grid] all-pts)))

(defn deduce-traces
  "Repeatedly deduces the grid until no new deductions can be made."
  [grid]
  (let [[modified new-grid] (deduce-traces-once grid)]
    (if modified
      (deduce-traces new-grid)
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

(defn next-dir
  "When arriving at p from the direction given, returns the next direction to travel in."
  [grid p from-dir]
  (case (get-in grid p)
    \| (if (= from-dir :up)
         :up
         :down)
    \- (if (= from-dir :left)
         :left
         :right)
    \F (if (= from-dir :up)
         :right
         :down)
    \7 (if (= from-dir :up)
         :left
         :down)
    \J (if (= from-dir :down)
         :left
         :up)
    \L (if (= from-dir :down)
         :right
         :up)))

(defn no-loop?
  "Returns true if no loop exists in the grid."
  ([grid]
   ;; Make sure every point in the grid is not part of a loop
   ;; Use 'visited' to ensure we only check each point once.
   (let [all-pts (for [r (range (count grid)) c (range (count (first grid)))] [r c])]
     (reduce (fn [v p]
               (if (contains? v p)
                 v
                 (let [[no-loop new-v] (no-loop? grid p)]
                   (if no-loop
                     (clojure.set/union v new-v)
                     (reduced false))))) #{} all-pts)))
  ([grid p]
   ;; Either this point cannot be part of a loop, or travelling on it doesn't produce a loop.
   (case (get-in grid p)
      \. [true #{p}]
      \# [true #{p}]
      \| (no-loop? grid (neighbour-pt p :up) p :up #{p})
      \- (no-loop? grid (neighbour-pt p :right) p :right #{p})
      \F (no-loop? grid (neighbour-pt p :right) p :right #{p})
      \7 (no-loop? grid (neighbour-pt p :down) p :down #{p})
      \J (no-loop? grid (neighbour-pt p :up) p :up #{p})
      \L (no-loop? grid (neighbour-pt p :up) p :up #{p})))
  ([grid p start from-dir visited]
   ;; If we're back at the start, this is a "full loop" if we use all the non-# tiles (i.e. problem is solved).
   ;; Otherwise, we found a loop.
   (if (= p start)
       (if (= (count visited) (reduce + (map (fn [row] (count (filter #(not= \# %) row))) grid)))
         [true (conj visited p)]  ;; loop contains all points
         [false (conj visited p)])
     (case (get-in grid p)
       \# (do (println "path led to #") [true (conj visited p)])
       \. [true (conj visited p)]
       ;; Keep travelling otherwise
       (let [d (next-dir grid p from-dir)]
         (recur grid (neighbour-pt p d) start d (conj visited p)))))))

(defn guess-at
  "Guesses what trace should be at the point. If simple, only returns a new grid if that is the only valid trace.
  Otherwise, returns a list of valid grids."
  [grid p simple?]
  (when (= (get-in grid p) \.)
    (let [known-adj (filter #(is-known grid (neighbour-pt p %)) all-dirs)
          known-conns (filter #(valid-conn grid p %) all-dirs)
          forced-conns (filter #(in? known-adj %) known-conns)
          possible-chars (filter (fn [c]
                                   (and (every? #(in? (char-dirs c) %) forced-conns)
                                        (every? #(in? known-conns %) (char-dirs c))))
                                 all-chars)
          new-grids (map #(deduce-traces (assoc-in grid p %)) possible-chars)
          valid-grids (filter no-loop? new-grids)]
      (if simple?
        (when (= (count valid-grids) 1)
          (first valid-grids))
        valid-grids))))

(defn guess-simple
  "Guesses all traces on the grid using only the 'simple' restriction."
  [grid]
  (let [all-pts (for [r (range (count grid)) c (range (count (first grid)))] [r c])]
    (reduce (fn [a p]
              (if-let [new-grid (guess-at a p true)]
                new-grid
                a)) grid all-pts)))

(defn guess-all
  "Guesses all traces on the grid. First uses 'guess-simple' to reduce the # of branches."
  [grid]
  (let [all-pts (for [r (range (count grid)) c (range (count (first grid)))] [r c])
        partial-grid (guess-simple grid)]
    ;; For each point, maintain all grids that are valid up to that point.
    ;; Then for each valid grid, try guessing a trace at the point, and then adding all new valid grids.
    (reduce (fn [all-grids p]
              (reduce (fn [a g]
                        (if-let [new-grids (guess-at g p false)]
                          (concat a new-grids)
                          (conj a g))) [] all-grids))
            [partial-grid] all-pts)))

(def input (-> (slurp "input.txt") (clojure.string/split #"\n")))

(def grid (mapv #(into [] (seq %)) input))

(defn part-1 []
  (grid-print-time (deduce-traces grid)))

(defn part-2 []
  (let [solved-grids (guess-all grid)]
    (assert (= (count solved-grids) 1))
    (grid-print-time (first solved-grids))))
