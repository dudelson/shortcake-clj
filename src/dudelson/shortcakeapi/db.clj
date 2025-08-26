(ns dudelson.shortcakeapi.db
  (:require [xtdb.api :as xt]
            [xtdb.node :as xtn]
            [environ.core :refer [env]]
            [clojure.java.io :as io]
            [clojure.edn :as edn]))

(def conn (atom nil))

(defn status [] (xt/status @conn))

(defn read [query] (xt/q @conn query))

(defn write [records]
  (xt/submit-tx @conn
                (vec (for [record records]
                       [::xt/put record]))))

(defn populate-dev []
  (xt/submit-tx
   @conn
   [[:sql "insert into heroes (_id, name, surname, hero) values (?, ?, ?, ?)"
     [1, "Clark", "Kent", "Superman"]
     [2, "James", "Logan", "Wolverine"]
     [3, "Steve", "Rogers", "CaptainAmerica"]
     [4, "Bruce", "Banner", "Hulk"]
     [5, "Bruce", "Wayne", "Batman"]]]))
  ;;(write
  ;; (-> (io/resource "db_fixtures.edn")
  ;;     slurp
  ;;     edn/read-string))

(defn init []
  (let [prod? (= (env :env) "PRODUCTION")]
    (swap! conn
           (fn [_]
             (if prod?
               nil  ;; TODO: connect to production server
               (xtn/start-node))))
    (when (not prod?) (populate-dev))))
