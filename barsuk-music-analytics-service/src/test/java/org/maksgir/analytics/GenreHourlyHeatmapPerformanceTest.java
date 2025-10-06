package org.maksgir.analytics;

import org.junit.jupiter.api.Test;
import org.maksgir.analytics.service.GenreHourlyHeatmapAnalyzer;
import org.maksgir.analytics.service.impl.CustomCollectorGenreHourlyHeatmapAnalyzer;
import org.maksgir.analytics.service.impl.IterativeGenreHourlyHeatmapAnalyzer;
import org.maksgir.analytics.service.impl.StreamGenreHourlyHeatmapAnalyzer;
import org.maksgir.service.TrackCatalogService;
import org.maksgir.service.UserCatalogService;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.Genre;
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

public class GenreHourlyHeatmapPerformanceTest {

    private final GenreHourlyHeatmapAnalyzer iterative = new IterativeGenreHourlyHeatmapAnalyzer();
    private final GenreHourlyHeatmapAnalyzer stream = new StreamGenreHourlyHeatmapAnalyzer();
    private final GenreHourlyHeatmapAnalyzer custom = new CustomCollectorGenreHourlyHeatmapAnalyzer();

    private final PlaybackEventGenerator eventGenerator;

    public GenreHourlyHeatmapPerformanceTest() {
        TrackFactory trackFactory = new TrackFactoryImpl();
        UserFactory userFactory = new UserFactoryImpl();
        PlaybackEventFactory eventFactory = new PlaybackEventFactoryImpl();

        TrackCatalogService trackCatalogService = new TrackCatalogService(new TrackFakerGenerator(trackFactory));
        UserCatalogService userCatalogService = new UserCatalogService(new UserFakerGenerator(userFactory));

        this.eventGenerator = new PlaybackEventGeneratorImpl(eventFactory, trackCatalogService, userCatalogService);
    }

    @Test
    void shouldComparePerformanceForGenreHourlyHeatmap() {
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

    private PerfResult measure(String name, GenreHourlyHeatmapAnalyzer analyzer, List<PlaybackEvent> events) {
        System.out.println("\n--- " + name + " ---");
        Instant start = Instant.now();
        Map<Integer, Map<Genre, Long>> result = analyzer.analyze(events);
        Instant end = Instant.now();
        long time = Duration.between(start, end).toMillis();
        System.out.println("Время выполнения: " + time + " мс");
        System.out.println("Количество часов в результате: " + result.size());
        return new PerfResult(name, time, result);
    }

    private void verifyEqual(PerfResult a, PerfResult b, PerfResult c) {
        System.out.println("\n--- ПРОВЕРКА КОРРЕКТНОСТИ РЕЗУЛЬТАТОВ ---");
        assertThat(a.result.keySet()).isEqualTo(b.result.keySet());
        assertThat(a.result.keySet()).isEqualTo(c.result.keySet());

        boolean ok = true;
        for (Integer hour : a.result.keySet()) {
            Map<Genre, Long> m1 = a.result.get(hour);
            Map<Genre, Long> m2 = b.result.get(hour);
            Map<Genre, Long> m3 = c.result.get(hour);
            if (!m1.equals(m2) || !m1.equals(m3)) {
                ok = false;
                System.out.println("❌ Несовпадение для часа: " + hour);
                System.out.println("  " + a.name + ": " + m1);
                System.out.println("  " + b.name + ": " + m2);
                System.out.println("  " + c.name + ": " + m3);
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

    private record PerfResult(String name, long time, Map<Integer, Map<Genre, Long>> result) {}
}


