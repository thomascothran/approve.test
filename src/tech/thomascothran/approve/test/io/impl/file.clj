(ns tech.thomascothran.approve.test.io.impl.file
  (:require [clojure.string :as str]
            [clojure.edn :as edn]
            [tech.thomascothran.approve.test.io :as io])
  (:import [java.io File FileNotFoundException]))

(defn- path-seq->string
  [path-seq]
  (str/join File/separator path-seq))

(defmethod io/write!
  :file
  [_store path string]
  (let [file (File. path)]
    (-> file (.getParentFile) (.mkdirs))
    (spit file string)))

(defmethod io/read
  :file
  [_store path]
  (try (-> (slurp path)
           (edn/read-string))
       (catch FileNotFoundException _)))

(defmethod io/make-path
  :file
  [_store {:keys [encoder input-type test-path validation-name root]
           :or {root ["test-resources" "approve"]}}]
  (let [extension-type (io/encoding-format->file-extension encoder)
        input-type (case input-type :received "received" :approved "approved")
        filename (str validation-name "." input-type "." extension-type)
        path-seq (reduce into root [test-path [filename]])]
    (path-seq->string path-seq)))
