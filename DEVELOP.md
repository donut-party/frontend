# Development Workflow

## Environment Setup

```shell
cd reference
npm install # only first time
npx shadow-cljs watch dev
```

[http://localhost:3333](http://localhost:3333)

## Tests

```shell
clojure -X:test       # clj tests for the cljc namespaces (test/**/*.clj)
clojure -X:test-cljs  # cljs tests
```
