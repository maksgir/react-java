package org.maksgir.analytics.collector.acc;

import org.maksgir.dao.enums.Genre;

import java.util.HashMap;
import java.util.Map;

public class GenreHourlyHeatmapAccumulator {
    private final Map<Integer, Map<Genre, Long>> data = new HashMap<>();

    public void add(int hour, Genre genre) {
        data.computeIfAbsent(hour, h -> new HashMap<>())
                .merge(genre, 1L, Long::sum);
    }

    public void merge(GenreHourlyHeatmapAccumulator other) {
        other.data.forEach((hour, map) -> {
            Map<Genre, Long> target = data.computeIfAbsent(hour, h -> new HashMap<>());
            map.forEach((g, c) -> target.merge(g, c, Long::sum));
        });
    }

    public Map<Integer, Map<Genre, Long>> snapshot() {
        return data;
    }
}


