package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.collector.CountryIntensityCollector;
import org.maksgir.analytics.service.CountryListeningIntensityAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;

import java.util.List;
import java.util.Map;

public class CustomCollectorCountryListeningIntensityAnalyzer implements CountryListeningIntensityAnalyzer {

    @Override
    public Map<String, Double> analyze(List<PlaybackEvent> playbackEvents) {
        if (playbackEvents == null || playbackEvents.isEmpty()) return Map.of();
        return playbackEvents.stream().collect(new CountryIntensityCollector());
    }
}


