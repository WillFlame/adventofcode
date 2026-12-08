(ns day8
  (:require clojure.string))

(defn password [pw n max-len]
  (if (>= (count pw) max-len)
    (apply str pw)
    (let [new-pw (concat pw (reverse (subvec pw (dec n) (+ n n -1))))]
      (recur (into [] new-pw) (inc n) max-len))))

(defn get-pw [seed start len]
  (let [pw (password (into [] (seq seed)) 1 (+ start len))]
    (subs pw (dec start) (+ start len -1))))

;; Returns the character at index i (0-indexed).
;; Observe that the added section grows by triangular numbers, n(n+1)/2, + seed length.
;; Find the nearest triangular number < i, figure out the offset, then go down a layer.
;; e.g. For the example,
;; s[11] = s[6] (n = 3 produces 6, which is 6+5: this is the base)
;; s[12] = s[5]
;; s[13] = s[4]
;; s[14] = s[3]
;; s[15] is next base
;; Going down a layer always sets i to 2 * n + offset.
;; Repeat until i is within seed range.
(defn get-pw-i [seed i]
  (if (< i (count seed))
    (nth seed i)
    (let [n (-> (Math/sqrt (+ 1 (* 8 (- i (count seed))))) (- 1) (/ 2))
          int-n (Math/floor n)
          base (+ (count seed) (* int-n (inc int-n) (/ 1 2)))
          offset (- i base)]
      (recur seed (- (* 2 int-n) offset)))))

(defn get-pw-2 [seed start len]
  (loop [i 0 pw []]
    (if (= i len)
      (apply str pw)
      (recur (inc i) (conj pw (get-pw-i seed (+ start i -1)))))))

(def input (-> (slurp "input.txt") (clojure.string/split #"\n")))

(defn part-1 []
  (get-pw "spwrnjck" 1680 16))

(defn part-2 []
  (get-pw-2 "spwrnjck" (+ 100000000000000 1680) 16))

(time (do
        (println (part-1))
        (println (part-2))))
