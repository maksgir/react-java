package org.maksgir.analytics.collector;

import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.domain.User;
import org.maksgir.dao.enums.Genre;

import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

import static org.maksgir.analytics.collector.EffectivenessAccumulator.MATCHES;
import static org.maksgir.analytics.collector.EffectivenessAccumulator.TOTAL_TRACKS;

public class RecommendationEffectivenessCollectorWithDelay
    implements Collector<PlaybackEvent, EffectivenessAccumulator, Double> {
    
    private final long delayMs;
    
    public RecommendationEffectivenessCollectorWithDelay(long delayMs) {
        this.delayMs = delayMs;
    }
    
    @Override
    public Supplier<EffectivenessAccumulator> supplier() {
        return EffectivenessAccumulator::new;
    }
    
    @Override
    public BiConsumer<EffectivenessAccumulator, PlaybackEvent> accumulator() {
        return (acc, event) -> {
            User user = event.getUser();
            var preferences = user.getPreferences();
            if (preferences == null) {
                // Если preferences null, считаем все треки как несовпадения
                acc.resultMap.merge(TOTAL_TRACKS, event.getRelatedTracks().size(), Integer::sum);
                return;
            }
            
            Set<Genre> favoriteGenres = preferences.favoriteGenres();
            
            for (Track track : event.getRelatedTracks()) {
                acc.resultMap.merge(TOTAL_TRACKS, 1, Integer::sum);
                if (favoriteGenres != null && 
                    !favoriteGenres.isEmpty() && 
                    favoriteGenres.contains(track.getGenre(delayMs))) {
                    acc.resultMap.merge(MATCHES, 1, Integer::sum);
                }
            }
        };
    }
    
    @Override
    public BinaryOperator<EffectivenessAccumulator> combiner() {
        return (acc1, acc2) -> {
            acc1.resultMap.merge(MATCHES, acc2.resultMap.getOrDefault(MATCHES, 0), Integer::sum);
            acc1.resultMap.merge(TOTAL_TRACKS, acc2.resultMap.getOrDefault(TOTAL_TRACKS, 0), Integer::sum);
            return acc1;
        };
    }
    
    @Override
    public Function<EffectivenessAccumulator, Double> finisher() {
        return EffectivenessAccumulator::finish;
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of(Characteristics.UNORDERED, Characteristics.CONCURRENT);
    }
}

