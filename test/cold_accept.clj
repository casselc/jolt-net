;; The first failing syscall must be accept, before any other errno path runs.
(require '[jolt.net :as net])
(with-open [listener (net/listen (net/endpoint "127.0.0.1" 0))]
  (when-not (= net/would-block (net/try-accept listener))
    (throw (ex-info "An idle listener should report would-block" {}))))
(println :accept-regression-passed)
