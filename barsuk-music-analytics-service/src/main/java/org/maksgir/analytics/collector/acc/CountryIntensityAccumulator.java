package org.maksgir.analytics.collector.acc;

import java.util.HashMap;
import java.util.Map;

public class CountryIntensityAccumulator {
    // country -> [sumTracks, sessions]
    private final Map<String, long[]> data = new HashMap<>();

    public void add(String country, int tracks) {
        long[] a = data.computeIfAbsent(country, k -> new long[2]);
        a[0] += tracks;
        a[1] += 1;
    }

    public void merge(CountryIntensityAccumulator other) {
        other.data.forEach((k, v) -> {
            long[] a = data.computeIfAbsent(k, kk -> new long[2]);
            a[0] += v[0];
            a[1] += v[1];
        });
    }

    public Map<String, long[]> snapshot() {
        return data;
    }
}


