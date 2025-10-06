package org.maksgir.analytics.collector;

import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.enums.Genre;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

public class GenreHourlyHeatmapCollector implements Collector<PlaybackEvent, Map<Integer, Map<Genre, Long>>, Map<Integer, Map<Genre, Long>>> {

    @Override
    public Supplier<Map<Integer, Map<Genre, Long>>> supplier() {
        return HashMap::new;
    }

    @Override
    public BiConsumer<Map<Integer, Map<Genre, Long>>, PlaybackEvent> accumulator() {
        return (acc, event) -> {
            if (event == null || event.getSessionStart() == null || event.getRelatedTracks() == null) return;
            int hour = event.getSessionStart().getHour();
            Map<Genre, Long> perHour = acc.computeIfAbsent(hour, h -> new HashMap<>());
            for (Track track : event.getRelatedTracks()) {
                if (track == null || track.getGenre() == null) continue;
                perHour.merge(track.getGenre(), 1L, Long::sum);
            }
        };
    }

    @Override
    public BinaryOperator<Map<Integer, Map<Genre, Long>>> combiner() {
        return (left, right) -> {
            right.forEach((hour, map) -> {
                Map<Genre, Long> target = left.computeIfAbsent(hour, h -> new HashMap<>());
                map.forEach((genre, cnt) -> target.merge(genre, cnt, Long::sum));
            });
            return left;
        };
    }

    @Override
    public Function<Map<Integer, Map<Genre, Long>>, Map<Integer, Map<Genre, Long>>> finisher() {
        return acc -> acc;
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of(Characteristics.UNORDERED, Characteristics.IDENTITY_FINISH);
    }
}


