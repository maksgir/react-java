package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.service.CountryListeningIntensityAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class StreamCountryListeningIntensityAnalyzer implements CountryListeningIntensityAnalyzer {

    @Override
    public Map<String, Double> analyze(List<PlaybackEvent> playbackEvents) {
        if (playbackEvents == null || playbackEvents.isEmpty()) return Map.of();

        return playbackEvents.stream()
                .filter(Objects::nonNull)
                .filter(e -> e.getUser() != null)
                .map(e -> new Entry(normalize(e.getUser().getCountry()), e.getRelatedTracks() == null ? 0 : e.getRelatedTracks().size()))
                .filter(en -> en.country != null)
                .collect(Collectors.groupingBy(
                        en -> en.country,
                        Collectors.collectingAndThen(
                                Collectors.summarizingInt(en -> en.tracks),
                                stats -> stats.getCount() == 0 ? 0.0 : stats.getAverage()
                        )
                ));
    }

    private String normalize(String country) {
        if (country == null) return null;
        String c = country.trim();
        return c.isEmpty() ? null : c;
    }

    private record Entry(String country, int tracks) {
    }
}


