package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.service.CountryListeningIntensityAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IterativeCountryListeningIntensityAnalyzer implements CountryListeningIntensityAnalyzer {

    @Override
    public Map<String, Double> analyze(List<PlaybackEvent> playbackEvents) {
        if (playbackEvents == null || playbackEvents.isEmpty()) return Map.of();

        Map<String, long[]> acc = new HashMap<>();

        for (PlaybackEvent event : playbackEvents) {
            if (event == null || event.getUser() == null) continue;
            String country = normalize(event.getUser().getCountry());
            if (country == null) continue;

            int tracks = event.getRelatedTracks() == null ? 0 : event.getRelatedTracks().size();

            long[] a = acc.computeIfAbsent(country, k -> new long[2]);
            a[0] += tracks;
            a[1] += 1;
        }

        Map<String, Double> result = new HashMap<>();
        for (Map.Entry<String, long[]> e : acc.entrySet()) {
            long sum = e.getValue()[0];
            long cnt = e.getValue()[1];
            if (cnt > 0) result.put(e.getKey(), sum / (double) cnt);
        }
        return result;
    }

    private String normalize(String country) {
        if (country == null) return null;
        String c = country.trim();
        return c.isEmpty() ? null : c;
    }
}


