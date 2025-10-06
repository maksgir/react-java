package org.maksgir.analytics;

import org.junit.jupiter.api.Test;
import org.maksgir.analytics.service.RecommendationEffectivenessAnalyzer;
import org.maksgir.analytics.service.impl.CustomCollectorRecommendationAnalyzer;
import org.maksgir.analytics.service.impl.IterativeRecommendationAnalyzer;
import org.maksgir.analytics.service.impl.StreamRecommendationAnalyzer;
import org.maksgir.catalog.TrackCatalogStore;
import org.maksgir.catalog.UserCatalogStore;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.SubscriptionType;
import org.maksgir.factory.PlaybackEventFactory;
import org.maksgir.factory.UserFactory;
import org.maksgir.factory.TrackFactory;
import org.maksgir.factory.impl.PlaybackEventFactoryImpl;
import org.maksgir.factory.impl.UserFactoryImpl;
import org.maksgir.factory.impl.TrackFactoryImpl;
import org.maksgir.generator.playback.PlaybackEventGenerator;
import org.maksgir.generator.track.impl.TrackFakerGenerator;
import org.maksgir.generator.user.UserGenerator;
import org.maksgir.generator.track.TrackGenerator;
import org.maksgir.generator.playback.impl.PlaybackEventGeneratorImpl;
import org.maksgir.generator.user.impl.UserFakerGenerator;
import org.maksgir.generator.user.impl.UserStaticGenerator;
import org.maksgir.generator.track.impl.TrackStaticGenerator;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class PerformanceComparisonTest {
    
    private final RecommendationEffectivenessAnalyzer iterativeAnalyzer = new IterativeRecommendationAnalyzer();
    private final RecommendationEffectivenessAnalyzer streamAnalyzer = new StreamRecommendationAnalyzer();
    private final RecommendationEffectivenessAnalyzer customCollectorAnalyzer = new CustomCollectorRecommendationAnalyzer();
    
    private final PlaybackEventGenerator eventGenerator;
    
    public PerformanceComparisonTest() {
        TrackFactory trackFactory = new TrackFactoryImpl();
        UserFactory userFactory = new UserFactoryImpl();
        PlaybackEventFactory eventFactory = new PlaybackEventFactoryImpl();
        
        TrackCatalogStore trackCatalogStore = new TrackCatalogStore(new TrackFakerGenerator(trackFactory));
        UserCatalogStore userCatalogStore = new UserCatalogStore(new UserFakerGenerator(userFactory));

        this.eventGenerator = new PlaybackEventGeneratorImpl(eventFactory, trackCatalogStore, userCatalogStore);
    }
    
    @Test
    void shouldComparePerformanceOfAllImplementations() {
        int[] dataSizes = {5000, 50000, 250000};
        
        for (int size : dataSizes) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("РАЗМЕР ДАННЫХ: " + size + " событий");
            System.out.println("=".repeat(60));
            
            System.out.println("Генерация тестовых данных...");
            Instant generationStart = Instant.now();
            List<PlaybackEvent> events = eventGenerator.generate(size);
            Instant generationEnd = Instant.now();
            
            long generationTime = java.time.Duration.between(generationStart, generationEnd).toMillis();
            System.out.println("Время генерации: " + generationTime + " мс");
            System.out.println("Сгенерировано событий: " + events.size());
            
            PerformanceResult iterativeResult = measurePerformance("Итерационная реализация", iterativeAnalyzer, events);
            PerformanceResult streamResult = measurePerformance("Stream API реализация", streamAnalyzer, events);
            PerformanceResult customResult = measurePerformance("Custom Collector реализация", customCollectorAnalyzer, events);
            
            verifyResultsConsistency(iterativeResult, streamResult, customResult);
            
            printPerformanceComparison(iterativeResult, streamResult, customResult);
        }
        
    }
    
    private PerformanceResult measurePerformance(String name, RecommendationEffectivenessAnalyzer analyzer, List<PlaybackEvent> events) {
        System.out.println("\n--- " + name + " ---");
        

        Instant start = Instant.now();
        Map<SubscriptionType, Double> result = analyzer.analyzeRecommendationEffectiveness(events);
        Instant end = Instant.now();
        
        long executionTime = Duration.between(start, end).toMillis();
        
        System.out.println("Время выполнения: " + executionTime + " мс");
        System.out.println("Результат: " + result);
        
        return new PerformanceResult(name, executionTime, result);
    }
    
    private void verifyResultsConsistency(PerformanceResult result1, PerformanceResult result2, PerformanceResult result3) {
        System.out.println("\n--- ПРОВЕРКА КОРРЕКТНОСТИ РЕЗУЛЬТАТОВ ---");
        
        assertThat(result1.result).hasSize(result2.result.size());
        assertThat(result1.result).hasSize(result3.result.size());
        
        boolean allResultsMatch = true;
        for (SubscriptionType type : result1.result.keySet()) {
            double value1 = result1.result.get(type);
            double value2 = result2.result.get(type);
            double value3 = result3.result.get(type);
            
            boolean match = Math.abs(value1 - value2) < 0.001 && Math.abs(value1 - value3) < 0.001;
            if (!match) {
                allResultsMatch = false;
                System.out.println("❌ ОШИБКА: Результаты не совпадают для " + type);
                System.out.println("  " + result1.name + ": " + value1);
                System.out.println("  " + result2.name + ": " + value2);
                System.out.println("  " + result3.name + ": " + value3);
            }
        }
        
        if (allResultsMatch) {
            System.out.println("✅ Все результаты идентичны");
        } else {
            throw new AssertionError("Результаты реализаций не совпадают!");
        }
    }
    
    private void printPerformanceComparison(PerformanceResult result1, PerformanceResult result2, PerformanceResult result3) {
        System.out.println("\n--- СРАВНЕНИЕ ПРОИЗВОДИТЕЛЬНОСТИ ---");
        
        long minTime = Math.min(Math.min(result1.executionTime, result2.executionTime), result3.executionTime);
        long maxTime = Math.max(Math.max(result1.executionTime, result2.executionTime), result3.executionTime);
        
        System.out.println("Самое быстрое время: " + minTime + " мс");
        System.out.println("Самое медленное время: " + maxTime + " мс");
        System.out.println("Разница: " + (maxTime - minTime) + " мс");
        System.out.println("Ускорение: " + String.format("%.2f", (double) maxTime / minTime) + "x");

    }

    private record PerformanceResult(String name, long executionTime, Map<SubscriptionType, Double> result) {
    }
}
