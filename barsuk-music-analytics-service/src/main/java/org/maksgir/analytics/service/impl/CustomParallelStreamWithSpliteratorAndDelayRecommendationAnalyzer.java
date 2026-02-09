package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.collector.RecommendationEffectivenessCollectorWithDelay;
import org.maksgir.analytics.service.RecommendationEffectivenessAnalyzer;
import org.maksgir.analytics.spliterator.PlaybackEventSpliterator;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.SubscriptionType;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class CustomParallelStreamWithSpliteratorAndDelayRecommendationAnalyzer implements RecommendationEffectivenessAnalyzer {
    private final long delayMs;

    public CustomParallelStreamWithSpliteratorAndDelayRecommendationAnalyzer(long delayMs) {
        this.delayMs = delayMs;
    }

    @Override
    public Map<SubscriptionType, Double> analyzeRecommendationEffectiveness(List<PlaybackEvent> playbackEvents) {
        PlaybackEventSpliterator spliterator = new PlaybackEventSpliterator(playbackEvents);
        return StreamSupport.stream(spliterator, true)
                .collect(Collectors.groupingBy(
                        event -> event.getUser().getSubscriptionType(),
                        new RecommendationEffectivenessCollectorWithDelay(delayMs)
                ));
    }
}


