package org.maksgir.analytics.service;

import org.maksgir.dao.domain.PlaybackEvent;

import java.util.List;
import java.util.Map;

public interface CountryListeningIntensityAnalyzer {
    Map<String, Double> analyze(List<PlaybackEvent> playbackEvents);
}


