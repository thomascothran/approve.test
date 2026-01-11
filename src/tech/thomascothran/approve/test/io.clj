(ns tech.thomascothran.approve.test.io
  (:refer-clojure :exclude [get read])
  (:require [tech.thomascothran.approve.test.io.impl.file]
            [tech.thomascothran.approve.test.io.impl.edn]))

(defmulti write!
  (fn [store _destination _x]
    store))

(defmulti read
  (fn [store _path] store))

(defmulti decode
  (fn [decoder x]
    [decoder (type x)]))

(defmulti encode
  (fn [encoder _x]
    encoder))

(defmulti encoding-format->file-extension
  identity)

(defmulti make-path
  (fn [store _opts]
    store))

(defn- -save!
  [store value {:keys [encoder]
                :or {encoder :edn/pretty-print}
                :as opts}]
  (let [encoded-value (encode encoder value)
        path (make-path store (assoc opts :encoder encoder))]
    (write! store path encoded-value)))

(defn save-approved!
  [store value opts]
  (-save! store value (assoc opts :input-type :approved)))

(defn save-received!
  [store value opts]
  (-save! store value (assoc opts :input-type :received)))

(defn- get
  [store {:keys [encoder]
          :or {encoder :edn/pretty-print}
          :as opts}]
  (let [path (make-path store (assoc opts :encoder encoder))]
    (read store path)))

(defn get-approved
  [store {:keys [encoder]
          :or {encoder :edn/pretty-print}
          :as opts}]
  (get store (assoc opts
                    :input-type :approved
                    :encoder encoder)))

(defn get-received
  [store {:keys [encoder]
          :or {encoder :edn/pretty-print}
          :as opts}]
  (get store (assoc opts
                    :input-type :received
                    :encoder encoder)))

(comment
  (let [opts {:approval-test-name "test"
              :validation-name "validation"}
        _ (save-approved! :file {:a 1} opts)]
    (get-approved :file opts)))

(comment
  (let [opts {:approval-test-name "testing-again"
              :validation-name "validation"}
        #_#__ (save-received! :file {:a 1} opts)]
    (get-received :file opts)))
