package org.maksgir.analytics;

import org.junit.jupiter.api.Test;
import org.maksgir.analytics.service.CountryListeningIntensityAnalyzer;
import org.maksgir.analytics.service.impl.CustomCollectorCountryListeningIntensityAnalyzer;
import org.maksgir.analytics.service.impl.IterativeCountryListeningIntensityAnalyzer;
import org.maksgir.analytics.service.impl.StreamCountryListeningIntensityAnalyzer;
import org.maksgir.service.TrackCatalogService;
import org.maksgir.service.UserCatalogService;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.factory.PlaybackEventFactory;
import org.maksgir.factory.TrackFactory;
import org.maksgir.factory.UserFactory;
import org.maksgir.factory.impl.PlaybackEventFactoryImpl;
import org.maksgir.factory.impl.TrackFactoryImpl;
import org.maksgir.factory.impl.UserFactoryImpl;
import org.maksgir.generator.playback.PlaybackEventGenerator;
import org.maksgir.generator.playback.impl.PlaybackEventGeneratorImpl;
import org.maksgir.generator.track.impl.TrackFakerGenerator;
import org.maksgir.generator.user.impl.UserFakerGenerator;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CountryIntensityPerformanceTest {

    private final CountryListeningIntensityAnalyzer iterative = new IterativeCountryListeningIntensityAnalyzer();
    private final CountryListeningIntensityAnalyzer stream = new StreamCountryListeningIntensityAnalyzer();
    private final CountryListeningIntensityAnalyzer custom = new CustomCollectorCountryListeningIntensityAnalyzer();

    private final PlaybackEventGenerator eventGenerator;

    public CountryIntensityPerformanceTest() {
        TrackFactory trackFactory = new TrackFactoryImpl();
        UserFactory userFactory = new UserFactoryImpl();
        PlaybackEventFactory eventFactory = new PlaybackEventFactoryImpl();

        TrackCatalogService trackCatalogService = new TrackCatalogService(new TrackFakerGenerator(trackFactory));
        UserCatalogService userCatalogService = new UserCatalogService(new UserFakerGenerator(userFactory));

        this.eventGenerator = new PlaybackEventGeneratorImpl(eventFactory, trackCatalogService, userCatalogService);
    }

    @Test
    void shouldComparePerformanceForCountryIntensity() {
        int[] dataSizes = {5000, 50000, 250000};

        for (int size : dataSizes) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("РАЗМЕР ДАННЫХ: " + size + " событий");
            System.out.println("=".repeat(60));

            System.out.println("Генерация тестовых данных...");
            Instant generationStart = Instant.now();
            List<PlaybackEvent> events = eventGenerator.generate(size);
            Instant generationEnd = Instant.now();
            long generationTime = Duration.between(generationStart, generationEnd).toMillis();
            System.out.println("Время генерации: " + generationTime + " мс");
            System.out.println("Сгенерировано событий: " + events.size());

            PerfResult r1 = measure("Итерационная", iterative, events);
            PerfResult r2 = measure("Stream API", stream, events);
            PerfResult r3 = measure("Custom Collector", custom, events);

            verifyEqual(r1, r2, r3);
            printTimes(r1, r2, r3);
        }
    }

    private PerfResult measure(String name, CountryListeningIntensityAnalyzer analyzer, List<PlaybackEvent> events) {
        System.out.println("\n--- " + name + " ---");
        Instant start = Instant.now();
        Map<String, Double> result = analyzer.analyze(events);
        Instant end = Instant.now();
        long time = Duration.between(start, end).toMillis();
        System.out.println("Время выполнения: " + time + " мс");
        System.out.println("Размер результата: " + result.size());
        return new PerfResult(name, time, result);
    }

    private void verifyEqual(PerfResult a, PerfResult b, PerfResult c) {
        System.out.println("\n--- ПРОВЕРКА КОРРЕКТНОСТИ РЕЗУЛЬТАТОВ ---");
        assertThat(a.result).hasSize(b.result.size());
        assertThat(a.result).hasSize(c.result.size());

        boolean ok = true;
        for (String country : a.result.keySet()) {
            double v1 = a.result.get(country);
            double v2 = b.result.getOrDefault(country, v1);
            double v3 = c.result.getOrDefault(country, v1);
            boolean match = Math.abs(v1 - v2) < 1e-9 && Math.abs(v1 - v3) < 1e-9;
            if (!match) {
                ok = false;
                System.out.println("❌ Несовпадение для страны: " + country);
                System.out.println("  " + a.name + ": " + v1);
                System.out.println("  " + b.name + ": " + v2);
                System.out.println("  " + c.name + ": " + v3);
            }
        }
        if (!ok) throw new AssertionError("Результаты реализаций не совпадают");
        System.out.println("✅ Все результаты идентичны");
    }

    private void printTimes(PerfResult r1, PerfResult r2, PerfResult r3) {
        System.out.println("\n--- СРАВНЕНИЕ ПРОИЗВОДИТЕЛЬНОСТИ ---");
        long min = Math.min(Math.min(r1.time, r2.time), r3.time);
        long max = Math.max(Math.max(r1.time, r2.time), r3.time);
        System.out.println("Самое быстрое время: " + min + " мс");
        System.out.println("Самое медленное время: " + max + " мс");
        System.out.println("Разница: " + (max - min) + " мс");
        System.out.println("Ускорение: " + String.format("%.2f", (double) max / min) + "x");
    }

    private record PerfResult(String name, long time, Map<String, Double> result) {}
}


