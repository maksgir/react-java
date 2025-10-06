package org.maksgir.analytics.service;

import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.Genre;

import java.util.List;
import java.util.Map;

public interface GenreHourlyHeatmapAnalyzer {
    Map<Integer, Map<Genre, Long>> analyze(List<PlaybackEvent> playbackEvents);
}


