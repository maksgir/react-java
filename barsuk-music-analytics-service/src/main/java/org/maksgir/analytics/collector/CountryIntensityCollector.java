package org.maksgir.analytics.collector;

import org.maksgir.dao.domain.PlaybackEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

public class CountryIntensityCollector implements Collector<PlaybackEvent, Map<String, long[]>, Map<String, Double>> {

    @Override
    public Supplier<Map<String, long[]>> supplier() {
        return HashMap::new;
    }

    @Override
    public BiConsumer<Map<String, long[]>, PlaybackEvent> accumulator() {
        return (acc, event) -> {
            if (event == null || event.getUser() == null) return;
            String country = normalize(event.getUser().getCountry());
            if (country == null) return;
            int tracks = event.getRelatedTracks() == null ? 0 : event.getRelatedTracks().size();
            long[] a = acc.computeIfAbsent(country, k -> new long[2]);
            a[0] += tracks;
            a[1] += 1;
        };
    }

    @Override
    public BinaryOperator<Map<String, long[]>> combiner() {
        return (left, right) -> {
            right.forEach((k, v) -> {
                long[] a = left.computeIfAbsent(k, kk -> new long[2]);
                a[0] += v[0];
                a[1] += v[1];
            });
            return left;
        };
    }

    @Override
    public Function<Map<String, long[]>, Map<String, Double>> finisher() {
        return acc -> {
            Map<String, Double> result = new HashMap<>();
            acc.forEach((k, v) -> {
                if (v[1] > 0) result.put(k, v[0] / (double) v[1]);
            });
            return result;
        };
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of();
    }

    private String normalize(String country) {
        if (country == null) return null;
        String c = country.trim();
        return c.isEmpty() ? null : c;
    }
}


