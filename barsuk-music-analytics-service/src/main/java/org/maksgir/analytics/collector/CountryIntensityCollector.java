package org.maksgir.analytics.collector;

import org.maksgir.analytics.collector.acc.CountryIntensityAccumulator;
import org.maksgir.dao.domain.PlaybackEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

public class CountryIntensityCollector implements Collector<PlaybackEvent, CountryIntensityAccumulator, Map<String, Double>> {

    @Override
    public Supplier<CountryIntensityAccumulator> supplier() {
        return CountryIntensityAccumulator::new;
    }

    @Override
    public BiConsumer<CountryIntensityAccumulator, PlaybackEvent> accumulator() {
        return (acc, event) -> {
            if (event == null || event.getUser() == null) return;
            String country = normalize(event.getUser().getCountry());
            if (country == null) return;
            int tracks = event.getRelatedTracks() == null ? 0 : event.getRelatedTracks().size();
            acc.add(country, tracks);
        };
    }

    @Override
    public BinaryOperator<CountryIntensityAccumulator> combiner() {
        return (left, right) -> {
            left.merge(right);
            return left;
        };
    }

    @Override
    public Function<CountryIntensityAccumulator, Map<String, Double>> finisher() {
        return acc -> {
            Map<String, Double> result = new HashMap<>();
            acc.snapshot().forEach((k, v) -> {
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


