package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.service.GenreHourlyHeatmapAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.Genre;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class StreamGenreHourlyHeatmapAnalyzer implements GenreHourlyHeatmapAnalyzer {

    @Override
    public Map<Integer, Map<Genre, Long>> analyze(List<PlaybackEvent> playbackEvents) {
        if (playbackEvents == null || playbackEvents.isEmpty()) return Map.of();

        return playbackEvents.stream()
                .filter(Objects::nonNull)
                .filter(e -> e.getSessionStart() != null && e.getRelatedTracks() != null)
                .flatMap(e -> e.getRelatedTracks().stream()
                        .filter(Objects::nonNull)
                        .filter(t -> t.getGenre() != null)
                        .map(t -> new Entry(e.getSessionStart().getHour(), t.getGenre())))
                .collect(Collectors.groupingBy(
                        en -> en.hour,
                        Collectors.groupingBy(
                                en -> en.genre,
                                Collectors.counting()
                        )
                ));
    }

    private record Entry(int hour, Genre genre) {}
}


