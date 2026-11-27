(ns donut.frontend.sync.response-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [donut.frontend.path :as p]
   [donut.frontend.sync.response :as dfsr]))

(defn sync-lifecycle
  [response-data]
  {:donut.frontend.sync.flow/resp {:response-data response-data}})

(defn apply-response
  [db response-data]
  (dfsr/handle-sync-response-data db (sync-lifecycle response-data)))

(def db
  (assoc-in {} (p/path :entity [:option])
            {1 {:options/id 1 :options/decision_id 7 :options/title "a"}
             2 {:options/id 2 :options/decision_id 7 :options/title "b"}
             3 {:options/id 3 :options/decision_id 8 :options/title "c"}}))

(defn options
  [db]
  (p/get-path db :entity [:option]))

(deftest replace-entities-test
  (testing "removes matching ents absent from the response, keeps others"
    (is (= {1 {:options/id 1 :options/decision_id 7 :options/title "a2"}
            3 {:options/id 3 :options/decision_id 8 :options/title "c"}}
           (options
            (apply-response db [[:replace-entities
                                 [:option :options/id
                                  [{:options/id 1 :options/decision_id 7 :options/title "a2"}]
                                  {:options/decision_id 7}]]])))))

  (testing "empty ents clears the matching collection"
    (is (= #{3}
           (set (keys (options (apply-response db [[:replace-entities
                                                    [:option :options/id [] {:options/decision_id 7}]]])))))))

  (testing "without where, ents replace the whole ent-type collection"
    (is (= {4 {:options/id 4}}
           (options (apply-response db [[:replace-entities [:option :options/id [{:options/id 4}]]]])))))

  (testing "works as a lone segment and when the ent type is not cached yet"
    (is (= {1 {:criteria/id 1}}
           (p/get-path (apply-response {} [:replace-entities [:criterion :criteria/id [{:criteria/id 1}] {:criteria/decision_id 7}]])
                       :entity [:criterion]))))

  (testing ":entities still only adds and replaces"
    (is (= #{1 2 3}
           (set (keys (options (apply-response db [[:entities [:option :options/id [{:options/id 1}]]]]))))))))
