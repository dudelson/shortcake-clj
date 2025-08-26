(ns dudelson.shortcakeapi.core
  (:require [io.pedestal.http :as http]
            [clojure.data.json :as json]
            [environ.core :refer [env]]
            [dudelson.shortcakeapi.db :as db])
  (:gen-class))

(defn hello-world [_]
  {:status 200 :body "Hello, world!"})

(defn get-heroes [_]
  (let [heroes
        (db/read "select * from heroes")]
        ;;(db/read
        ;; (quote
        ;;  {:find [name surname hero]
        ;;   :where [[e :name name]
        ;;           [e :surname surname]
        ;;           [e :hero hero]]})]
    {:status 200 :body (json/write-str heroes)}))

(defn get-hero [{{:keys [hero]} :path-params {:keys [extended]} :query-params}]
  (if-let [hero-record
           (first (db/read ["select * from heroes where heroes.hero = ?" hero]))]
           ;;(db/read
           ;; `{:find [name surname]
           ;;   :where [[e :hero ~hero]
           ;;           [e :name name]
           ;;           [e :surname surname]]}]
    {:status 200 :body (json/write-str (if extended hero-record (dissoc hero-record :hero)))}
    ;;{:status 200 :body hero-record}
    {:status 404}))

(def service-map
  {::http/routes #{["/" :get hello-world :route-name :hello-world]
                   ["/heroes" :get get-heroes :route-name :get-heroes]
                   ["/heroes/:hero" :get get-hero :route-name :get-hero]}
   ::http/type  :immutant
   ::http/host  "0.0.0.0"
   ::http/join? false
   ::http/port  (Integer. (or (env :port) 5679))})

(defn -main [& args]
  (db/init)
  (println "db initialized successfully")
  ;;(println (db/status))
  ;;(let [hero "Superman"]
  ;;  (println (db/read ["select * from heroes where heroes.hero = ?" hero])))
  (-> service-map http/create-server http/start)
  (println "webserver initialized successfully"))
