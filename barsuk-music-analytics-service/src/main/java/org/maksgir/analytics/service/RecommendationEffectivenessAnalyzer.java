package org.maksgir.analytics.service;

import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.SubscriptionType;

import java.util.List;
import java.util.Map;

public interface RecommendationEffectivenessAnalyzer {
    
    /**
     * Анализирует эффективность рекомендательной системы по типам подписки
     * 
     * @param playbackEvents список событий прослушивания
     * @return мапа где ключ - тип подписки, значение - эффективность рекомендаций (0.0 - 1.0)
     */
    Map<SubscriptionType, Double> analyzeRecommendationEffectiveness(List<PlaybackEvent> playbackEvents);
}
