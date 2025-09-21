package org.maksgir.analytics.impl;

import org.maksgir.analytics.RecommendationEffectivenessAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.domain.User;
import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.enums.SubscriptionType;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Реализация анализа эффективности рекомендательной системы с использованием Stream API и стандартных коллекторов
 */
public class StreamRecommendationAnalyzer implements RecommendationEffectivenessAnalyzer {

    @Override
    public Map<SubscriptionType, Double> analyzeRecommendationEffectiveness(List<PlaybackEvent> playbackEvents) {
        return playbackEvents.stream()
                .collect(Collectors.groupingBy(
                        event -> event.getUser().getSubscriptionType(),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                events -> events.stream()
                                        .flatMap(event ->
                                                event.getRelatedTracks().stream()
                                                        .map(track -> new AbstractMap.SimpleEntry<>(event.getUser(), track))
                                        )
                                        .collect(Collectors.collectingAndThen(
                                                Collectors.toList(),
                                                entries -> entries.isEmpty() ? 0.0 :
                                                        entries.stream()
                                                                .mapToInt(entry -> {
                                                                    Set<Genre> favoriteGenres = entry.getKey().getPreferences().favoriteGenres();
                                                                    return (favoriteGenres != null &&
                                                                            !favoriteGenres.isEmpty() &&
                                                                            favoriteGenres.contains(entry.getValue().getGenre())) ? 1 : 0;
                                                                })
                                                                .summaryStatistics()
                                                                .getAverage()
                                        ))
                        )
                ));
    }
}
