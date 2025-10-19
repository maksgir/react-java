package org.maksgir.analytics.collector;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class EffectivenessAccumulator {
    static final String MATCHES = "MATCHES";
    static final String TOTAL_TRACKS = "TOTAL";
    Map<String, Integer> resultMap;

    public EffectivenessAccumulator() {
        this.resultMap = new ConcurrentHashMap<>();
        resultMap.put(MATCHES, 0);
        resultMap.put(TOTAL_TRACKS, 0);
    }

    public Double finish() {
        return resultMap.get(TOTAL_TRACKS) > 0 ?
                (double) resultMap.get(MATCHES) / resultMap.get(TOTAL_TRACKS) : 0.0;
    }
}
