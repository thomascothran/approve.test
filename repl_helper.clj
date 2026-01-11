(require
 '[tech.thomascothran.approve.test.io :as io]
 '[tech.thomascothran.approve.test.alpha :refer [with-io-recording]])

(ns dev
  (:require [tech.thomascothran.approve.test.with-io-recording-test :as test-ns]))

(defn run-debug []
  (println "Resetting memory store...")
  (reset! io/memory-store {})

  (println "Running with-io-recording...")
  (test-ns/with-io-recording :test1 [#'test-ns/test-fn]
    (test-ns/test-fn 3))

  (println "Checking recording...")
  (let [rec (io/recording-read :memory "tech.thomascothran.approve.test.with-io-recording-test" :test1 "#'tech.thomascothran.approve.test.with-io-recording-test/test-fn")]
    (prn rec)
    (assert (= [{:inputs [3] :output 9}] rec) "Recording mismatch")
    (println "Success! Recording matches expected value.")))

(comment
  (run-debug))