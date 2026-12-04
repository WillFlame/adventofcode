(ns day4)

(defn transpose [m]
  (apply mapv vector m))

;; Checks whether there is at most one non-? character.
(defn valid-set [chars]
  (reduce (fn [a c]
            (let [newA (if (= c \?) a (conj a c))]
              (if (> (count newA) 1)
                (reduced false)
                newA)))
          #{} chars))

;; Tries to figure out the minimum length by trying all lengths, starting from 2.
;; A length works if, when partitioning the string into those lengths, every index
;; contains a valid set of chars across all partitions.
(defn bash-barcode [chars]
  (loop [len 2]
    (if (= len (count chars))
      len
      (let [partitions (partition len chars)]
        (if (every? valid-set (transpose partitions))
          len
          (recur (inc len)))))))

(defn produce-barcode [chars]
  (let [freqs (frequencies chars)]
    (cond
      (= (count freqs) 1) 1
      (and (= (count freqs) 2)
           (freqs \?)) 1
      :else (bash-barcode chars))))

(defn part-1 [input]
  (let [all-chars (map seq input)]
    (reduce + (map produce-barcode all-chars))))

(defn part-2 [input]
  (let [long-input (apply str input)]
    (produce-barcode long-input)))

(let [input (-> (slurp "input.txt") (clojure.string/split #"\n"))]
  (time (println (part-1 input)))
  (time (println (part-2 input))))
