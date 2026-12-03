(ns day3
  (:require clojure.string
            clojure.set))

;; Try all possible pairs, using the 2nd point as the diagonal point.
;; Divide by 2 at the end since all squares will be double-counted.
(defn count-squares [pts]
  (let [all-pts (into #{} pts)]
    (loop [i 0 sum 0]
      (if (< i (count pts))
        (let [[x1 y1] (nth pts i)
              squares (->> (drop (inc i) pts)
                           (filter (fn [[x2 y2]]
                                     (and
                                      (not= x1 x2)
                                      (not= y1 y2)
                                      (contains? all-pts [x1 y2])
                                      (contains? all-pts [x2 y1])
                                      (= (abs (- x1 x2)) (abs (- y1 y2)))))))]
          (recur (inc i) (+ sum (count squares))))
        (/ sum 2)))))

;; Given 2 points forming one side of the square, generate the other 2 points.
(defn gen-square [[x1 y1] [x2 y2]]
  (let [dx (- x2 x1)
        dy (- y2 y1)
        pt3 (map + [x2 y2] [dy (- dx)])
        pt4 (map + pt3 [(- dx) (- dy)])]
    [[x1 y1] [x2 y2] pt3 pt4]))

;; Checks whether the two points form a square with trees at all 4 corners.
(defn attempt-square [all-pts pt1 pt2]
  (let [square (gen-square pt1 pt2)]
    (every? #(contains? all-pts %) square)))

;; Try all possible pairs, using the 2nd point as forming one side of the square.
;; Again, divide by 2 at the end since all squares will be double-counted.
(defn count-squares-2 [pts]
  (let [all-pts (into #{} pts)]
    (loop [i 0 sum 0]
      (if (< i (count pts))
        (let [pt1 (nth pts i)
              squares (->> (drop (inc i) pts)
                           (filter #(attempt-square all-pts pt1 %)))]
          (recur (inc i) (+ sum (count squares))))
        (/ sum 2)))))

(defn char-coords [row line]
  (->> (map-indexed vector (seq line))
       (filter (fn [[_ c]] (= c \#)))
       (map (fn [[i _]] [row i]))))

(let [input (-> (slurp "input.txt") (clojure.string/split #"\n"))
      pts (->> (map-indexed vector input)
               (mapcat #(apply char-coords %)))]
  (println (count-squares pts))
  (println (count-squares-2 pts)))
