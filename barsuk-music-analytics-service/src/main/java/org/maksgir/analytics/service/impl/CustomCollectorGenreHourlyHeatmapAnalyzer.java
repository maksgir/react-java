package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.collector.GenreHourlyHeatmapCollector;
import org.maksgir.analytics.service.GenreHourlyHeatmapAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.Genre;

import java.util.List;
import java.util.Map;

public class CustomCollectorGenreHourlyHeatmapAnalyzer implements GenreHourlyHeatmapAnalyzer {

    @Override
    public Map<Integer, Map<Genre, Long>> analyze(List<PlaybackEvent> playbackEvents) {
        if (playbackEvents == null || playbackEvents.isEmpty()) return Map.of();
        return playbackEvents.stream().collect(new GenreHourlyHeatmapCollector());
    }
}


