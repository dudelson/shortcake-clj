(ns dudelson.shortcakeapi.core
  (:require [io.pedestal.http :as http]
            [environ.core :refer [env]]))

(defn hello-world [_]
  {:status 200 :body "Hello, world!"})

(def service-map
  {::http/routes #{["/" :get hello-world :route-name :hello-world]}
   ::http/type  :immutant
   ::http/host  "0.0.0.0"
   ::http/join? false
   ::http/port  (Integer. (or (env :port) 5679))})

(defn -main [] (-> service-map http/create-server http/start))
