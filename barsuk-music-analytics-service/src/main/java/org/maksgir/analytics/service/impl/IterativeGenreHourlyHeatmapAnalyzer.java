package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.service.GenreHourlyHeatmapAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.enums.Genre;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IterativeGenreHourlyHeatmapAnalyzer implements GenreHourlyHeatmapAnalyzer {

    @Override
    public Map<Integer, Map<Genre, Long>> analyze(List<PlaybackEvent> playbackEvents) {
        if (playbackEvents == null || playbackEvents.isEmpty()) return Map.of();

        Map<Integer, Map<Genre, Long>> heatmap = new HashMap<>();

        for (PlaybackEvent event : playbackEvents) {
            if (event == null || event.getRelatedTracks() == null || event.getSessionStart() == null) continue;
            int hour = event.getSessionStart().getHour();
            Map<Genre, Long> perHour = heatmap.computeIfAbsent(hour, h -> new HashMap<>());
            for (Track track : event.getRelatedTracks()) {
                if (track == null || track.getGenre() == null) continue;
                perHour.merge(track.getGenre(), 1L, Long::sum);
            }
        }
        return heatmap;
    }
}


