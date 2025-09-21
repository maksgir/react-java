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

public class RecommendationEffectivenessCollector
    implements Collector<PlaybackEvent, EffectivenessAccumulator, Double> {
    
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
                acc.totalTracks += event.getRelatedTracks().size();
                return;
            }
            
            Set<Genre> favoriteGenres = preferences.favoriteGenres();
            
            for (Track track : event.getRelatedTracks()) {
                acc.totalTracks++;
                if (favoriteGenres != null && 
                    !favoriteGenres.isEmpty() && 
                    favoriteGenres.contains(track.getGenre())) {
                    acc.matches++;
                }
            }
        };
    }
    
    @Override
    public BinaryOperator<EffectivenessAccumulator> combiner() {
        return (acc1, acc2) -> {
            acc1.matches += acc2.matches;
            acc1.totalTracks += acc2.totalTracks;
            return acc1;
        };
    }
    
    @Override
    public Function<EffectivenessAccumulator, Double> finisher() {
        return acc -> acc.totalTracks > 0 ? 
            (double) acc.matches / acc.totalTracks : 0.0;
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of(Characteristics.UNORDERED);
    }
}