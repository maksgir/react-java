package org.maksgir.bench;

import org.maksgir.analytics.service.RecommendationEffectivenessAnalyzer;
import org.maksgir.analytics.service.impl.CustomParallelStreamRecommendationAnalyzer;
import org.maksgir.analytics.service.impl.CustomParallelStreamWithDelayRecommendationAnalyzer;
import org.maksgir.analytics.service.impl.CustomParallelStreamWithSpliteratorAndDelayRecommendationAnalyzer;
import org.maksgir.analytics.service.impl.CustomParallelStreamWithSpliteratorRecommendationAnalyzer;
import org.maksgir.analytics.service.impl.CustomStreamWithDelayRecommendationAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.enums.SubscriptionType;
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
import org.maksgir.service.TrackCatalogService;
import org.maksgir.service.UserCatalogService;
import org.openjdk.jmh.annotations.*;

import java.util.List;
import java.util.Map;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(MILLISECONDS)
@Warmup(iterations = 1, time = 500, timeUnit = MILLISECONDS)
@Measurement(iterations = 3, time = 500, timeUnit = MILLISECONDS)
@Fork(1)
public class RecommendationJmhBench {

    @Param({"5000", "50000"})
    int size;

    @Param({"1"}) // 1ms delay
    int delayMs;

    private List<PlaybackEvent> events;

    private RecommendationEffectivenessAnalyzer seqNoDelay;
    private RecommendationEffectivenessAnalyzer seqWithDelay;
    private RecommendationEffectivenessAnalyzer parNoDelay;
    private RecommendationEffectivenessAnalyzer parWithDelay;
    private RecommendationEffectivenessAnalyzer parSpliteratorNoDelay;
    private RecommendationEffectivenessAnalyzer parSpliteratorWithDelay;

    @Setup(Level.Trial)
    public void setup() {
        TrackFactory trackFactory = new TrackFactoryImpl();
        UserFactory userFactory = new UserFactoryImpl();
        PlaybackEventFactory eventFactory = new PlaybackEventFactoryImpl();

        TrackCatalogService trackCatalog = new TrackCatalogService(new TrackFakerGenerator(trackFactory));
        UserCatalogService userCatalog = new UserCatalogService(new UserFakerGenerator(userFactory));

        PlaybackEventGenerator eventGenerator = new PlaybackEventGeneratorImpl(eventFactory, trackCatalog, userCatalog);
        events = eventGenerator.generate(size);

        // analyzers
        seqNoDelay = new CustomStreamWithDelayRecommendationAnalyzer(0);
        seqWithDelay = new CustomStreamWithDelayRecommendationAnalyzer(delayMs);
        parNoDelay = new CustomParallelStreamRecommendationAnalyzer();
        parWithDelay = new CustomParallelStreamWithDelayRecommendationAnalyzer(delayMs);
        parSpliteratorNoDelay = new CustomParallelStreamWithSpliteratorRecommendationAnalyzer();
        parSpliteratorWithDelay = new CustomParallelStreamWithSpliteratorAndDelayRecommendationAnalyzer(delayMs);
    }

    @Benchmark
    @Threads(1)
    public Map<SubscriptionType, Double> sequential_no_delay() {
        return seqNoDelay.analyzeRecommendationEffectiveness(events);
    }

    @Benchmark
    @Threads(1)
    public Map<SubscriptionType, Double> sequential_with_delay() {
        return seqWithDelay.analyzeRecommendationEffectiveness(events);
    }

    @Benchmark
    @Threads(1)
    public Map<SubscriptionType, Double> parallel_no_delay() {
        return parNoDelay.analyzeRecommendationEffectiveness(events);
    }

    @Benchmark
    @Threads(1)
    public Map<SubscriptionType, Double> parallel_with_delay() {
        return parWithDelay.analyzeRecommendationEffectiveness(events);
    }

    @Benchmark
    @Threads(1)
    public Map<SubscriptionType, Double> parallel_spliterator_no_delay() {
        return parSpliteratorNoDelay.analyzeRecommendationEffectiveness(events);
    }

    @Benchmark
    @Threads(1)
    public Map<SubscriptionType, Double> parallel_spliterator_with_delay() {
        return parSpliteratorWithDelay.analyzeRecommendationEffectiveness(events);
    }
}


