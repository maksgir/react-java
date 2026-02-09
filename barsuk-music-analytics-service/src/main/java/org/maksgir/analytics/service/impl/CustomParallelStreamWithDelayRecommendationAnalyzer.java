package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.collector.RecommendationEffectivenessCollector;
import org.maksgir.analytics.collector.RecommendationEffectivenessCollectorWithDelay;
import org.maksgir.analytics.service.RecommendationEffectivenessAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.SubscriptionType;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CustomParallelStreamWithDelayRecommendationAnalyzer implements RecommendationEffectivenessAnalyzer {

    private final long delayMs;

    public CustomParallelStreamWithDelayRecommendationAnalyzer(long delayMs) {
        this.delayMs = delayMs;
    }

    @Override
    public Map<SubscriptionType, Double> analyzeRecommendationEffectiveness(List<PlaybackEvent> playbackEvents) {
        if (playbackEvents == null || playbackEvents.isEmpty()) return Map.of();
        
        return playbackEvents.parallelStream()
                .collect(Collectors.groupingBy(
                        event -> event.getUser().getSubscriptionType(),
                        new RecommendationEffectivenessCollectorWithDelay(delayMs)
                ));
    }
}
