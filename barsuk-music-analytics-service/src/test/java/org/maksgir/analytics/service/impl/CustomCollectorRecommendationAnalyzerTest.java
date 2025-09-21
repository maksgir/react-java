package org.maksgir.analytics.service.impl;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.maksgir.analytics.BaseRecommendationAnalyzerTest;
import org.maksgir.analytics.service.RecommendationEffectivenessAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.SubscriptionType;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CustomCollectorRecommendationAnalyzerTest extends BaseRecommendationAnalyzerTest {
    
    private RecommendationEffectivenessAnalyzer analyzer;
    
    @BeforeEach
    void setUp() {
        analyzer = new CustomCollectorRecommendationAnalyzer();
    }
    
    @Test
    void shouldAnalyzeRecommendationEffectiveness() {
        List<PlaybackEvent> events = createTestData();
        Map<SubscriptionType, Double> expected = getExpectedResults();
        
        Map<SubscriptionType, Double> result = analyzer.analyzeRecommendationEffectiveness(events);
        
        assertThat(result).hasSize(2);
        assertThat(result.get(SubscriptionType.FREE))
            .isCloseTo(expected.get(SubscriptionType.FREE), Offset.offset(0.001));
        assertThat(result.get(SubscriptionType.PREMIUM))
            .isCloseTo(expected.get(SubscriptionType.PREMIUM), Offset.offset(0.001));
    }
    
    @Test
    void shouldHandleEmptyList() {
        List<PlaybackEvent> events = List.of();
        
        Map<SubscriptionType, Double> result = analyzer.analyzeRecommendationEffectiveness(events);
        
        assertThat(result).isEmpty();
    }
    
    @Test
    void shouldHandleSingleEvent() {
        List<PlaybackEvent> events = createTestData().subList(0, 1);
        
        Map<SubscriptionType, Double> result = analyzer.analyzeRecommendationEffectiveness(events);
        
        assertThat(result).hasSize(1);
        assertThat(result.get(SubscriptionType.FREE)).isEqualTo(0.5); // 2 совпадения из 4 треков
    }
    
    @Test
    void shouldHandleUserWithNoFavoriteGenres() {
        List<PlaybackEvent> events = createTestData();
        // Добавляем событие с пользователем без любимых жанров
        events.add(createPlaybackEvent("event5", 
            createUser("no_genres_user", SubscriptionType.FREE, Set.of()),
            List.of(createTrack("track13", "Any Song", org.maksgir.dao.enums.Genre.ROCK))));
        
        Map<SubscriptionType, Double> result = analyzer.analyzeRecommendationEffectiveness(events);
        
        assertThat(result).hasSize(2);
        // FREE должен быть меньше из-за добавленного события с 0 совпадениями
        assertThat(result.get(SubscriptionType.FREE)).isLessThan(0.5);
    }
    
    @Test
    void shouldHandleUserWithNullPreferences() {
        List<PlaybackEvent> events = createTestData();
        // Создаем пользователя с null preferences
        org.maksgir.dao.domain.User userWithNullPrefs = new org.maksgir.dao.domain.User(
            "null_prefs_user",
            "user_null_prefs",
            java.time.LocalDate.of(2020, 1, 1),
            SubscriptionType.FREE,
            null, // null preferences
            "USA",
            25
        );
        
        events.add(createPlaybackEvent("event6", userWithNullPrefs, 
            List.of(createTrack("track14", "Any Song", org.maksgir.dao.enums.Genre.ROCK))));
        
        Map<SubscriptionType, Double> result = analyzer.analyzeRecommendationEffectiveness(events);
        
        assertThat(result).hasSize(2);
        // Должен обработать без исключений
        assertThat(result.get(SubscriptionType.FREE)).isNotNull();
    }
    
    @Test
    void shouldHandleEventWithEmptyTracks() {
        List<PlaybackEvent> events = createTestData();
        // Добавляем событие с пустым списком треков
        events.add(createPlaybackEvent("event7", 
            createUser("empty_tracks_user", SubscriptionType.FREE, Set.of(org.maksgir.dao.enums.Genre.ROCK)), 
            List.of())); // пустой список треков
        
        Map<SubscriptionType, Double> result = analyzer.analyzeRecommendationEffectiveness(events);
        
        assertThat(result).hasSize(2);
        // Должен обработать без исключений
        assertThat(result.get(SubscriptionType.FREE)).isNotNull();
    }
    
    @Test
    void shouldProduceSameResultsAsOtherImplementations() {
        List<PlaybackEvent> events = createTestData();
        RecommendationEffectivenessAnalyzer iterativeAnalyzer = new IterativeRecommendationAnalyzer();
        RecommendationEffectivenessAnalyzer streamAnalyzer = new StreamRecommendationAnalyzer();
        
        Map<SubscriptionType, Double> customResult = analyzer.analyzeRecommendationEffectiveness(events);
        Map<SubscriptionType, Double> iterativeResult = iterativeAnalyzer.analyzeRecommendationEffectiveness(events);
        Map<SubscriptionType, Double> streamResult = streamAnalyzer.analyzeRecommendationEffectiveness(events);
        
        assertThat(customResult).hasSize(iterativeResult.size());
        assertThat(customResult).hasSize(streamResult.size());
        
        for (SubscriptionType type : customResult.keySet()) {
            assertThat(customResult.get(type))
                .isCloseTo(iterativeResult.get(type), Offset.offset(0.001));
            assertThat(customResult.get(type))
                .isCloseTo(streamResult.get(type), Offset.offset(0.001));
        }
    }

}
