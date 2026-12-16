;; Run as the first poller operation in a fresh process with an empty cache.
(require '[jolt.net.poller :as p])
(let [q (p/open)]
  (try
    (dotimes [_ 3]
      (p/wake! q)
      (p/wake! q)
      (let [events (p/await-ready q 0)]
        (when-not (and (= [] events) (false? @(:wake-pending q)))
          (throw (ex-info "wake did not drain" {:events events})))))
    ;; A workaround that ignores code 2 must fail this check.
    (let [fault (assoc q :jolt.net/wake-read-call
                       (fn [_ _ _] {:result -1 :code 2}))]
      (p/wake! fault)
      (let [data (try (p/await-ready fault 0) nil
                      (catch :default e (ex-data e)))]
        (when-not (= [:wake-read 2] [(:jolt.net/op data) (:jolt.net/code data)])
          (throw (ex-info "lost injected native error" {:observed data})))))
    (finally (p/close! q))))
(println :wake-regression-passed)
