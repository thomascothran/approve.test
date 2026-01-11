(ns tech.thomascothran.approve.test.io.impl.edn
  (:require [clojure.pprint :as pp]
            [clojure.edn :as edn]
            [tech.thomascothran.approve.test.io :as io]))

(defmethod io/decode
  [:edn/pretty-print String]
  [_ x]
  (edn/read-string x))

(defmethod io/encode
  :edn/pretty-print
  [_ value]
  (let [encoded-value (with-out-str (pp/pprint value))
        decoded-value (io/decode :edn/pretty-print encoded-value)]
    (when (not= value decoded-value)
      (throw (ex-info "Cannot round trip values"
                      {:value value
                       :encoded-value encoded-value
                       :decoded-value decoded-value})))
    encoded-value))

(defmethod io/encoding-format->file-extension
  :edn/pretty-print
  [_] "edn")

(comment
  (io/encode :edn/pretty-print {:a 1}))

(comment
  (let [e (io/encode :edn/pretty-print {:a 1})
        d (io/decode :edn/pretty-print e)]
    d))
