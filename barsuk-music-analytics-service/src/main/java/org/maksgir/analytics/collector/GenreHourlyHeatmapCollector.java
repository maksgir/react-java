package org.maksgir.analytics.collector;

import org.maksgir.analytics.collector.acc.GenreHourlyHeatmapAccumulator;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.enums.Genre;

import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

public class GenreHourlyHeatmapCollector implements Collector<PlaybackEvent, GenreHourlyHeatmapAccumulator, Map<Integer, Map<Genre, Long>>> {

    @Override
    public Supplier<GenreHourlyHeatmapAccumulator> supplier() {
        return GenreHourlyHeatmapAccumulator::new;
    }

    @Override
    public BiConsumer<GenreHourlyHeatmapAccumulator, PlaybackEvent> accumulator() {
        return (acc, event) -> {
            if (event == null || event.getSessionStart() == null || event.getRelatedTracks() == null) return;
            int hour = event.getSessionStart().getHour();
            for (Track track : event.getRelatedTracks()) {
                if (track == null || track.getGenre() == null) continue;
                acc.add(hour, track.getGenre());
            }
        };
    }

    @Override
    public BinaryOperator<GenreHourlyHeatmapAccumulator> combiner() {
        return (left, right) -> { left.merge(right); return left; };
    }

    @Override
    public Function<GenreHourlyHeatmapAccumulator, Map<Integer, Map<Genre, Long>>> finisher() {
        return GenreHourlyHeatmapAccumulator::snapshot;
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of(Characteristics.UNORDERED, Characteristics.IDENTITY_FINISH);
    }
}


