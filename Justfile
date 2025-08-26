dev:
  clojure -M:dev

repl:
  clojure -M:test/env:repl/reloaded

build:
  clojure -T:build uberjar
