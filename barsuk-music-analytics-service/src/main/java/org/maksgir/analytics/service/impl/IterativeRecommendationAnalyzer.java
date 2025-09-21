package org.maksgir.analytics.service.impl;

import org.maksgir.analytics.service.RecommendationEffectivenessAnalyzer;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.domain.User;
import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.enums.SubscriptionType;

import java.util.*;

/**
 * Реализация анализа эффективности рекомендательной системы с использованием итерационных циклов
 */
public class IterativeRecommendationAnalyzer implements RecommendationEffectivenessAnalyzer {
    
    @Override
    public Map<SubscriptionType, Double> analyzeRecommendationEffectiveness(List<PlaybackEvent> playbackEvents) {


        Map<SubscriptionType, List<PlaybackEvent>> eventsBySubscription = new HashMap<>();

        for (PlaybackEvent event : playbackEvents) {
            SubscriptionType subscriptionType = event.getUser().getSubscriptionType();
            eventsBySubscription.computeIfAbsent(subscriptionType, k -> new ArrayList<>()).add(event);
        }

        Map<SubscriptionType, Double> result = new HashMap<>();


        for (Map.Entry<SubscriptionType, List<PlaybackEvent>> entry : eventsBySubscription.entrySet()) {
            SubscriptionType subscriptionType = entry.getKey();
            List<PlaybackEvent> events = entry.getValue();

            int totalMatches = 0;
            int totalTracks = 0;

            for (PlaybackEvent event : events) {
                User user = event.getUser();
                List<Track> tracks = event.getRelatedTracks();

                int matches = countGenreMatches(user, tracks);
                totalMatches += matches;
                totalTracks += tracks.size();
            }

            double effectiveness = totalTracks > 0 ? (double) totalMatches / totalTracks : 0.0;
            result.put(subscriptionType, effectiveness);
        }
        

        return result;
    }
    
    /**
     * Подсчитывает количество совпадений жанров между любимыми жанрами пользователя и треками в сессии
     * 
     * @param user пользователь
     * @param tracks список треков из сессии
     * @return количество совпадений
     */
    private int countGenreMatches(User user, List<Track> tracks) {
        if (user.getPreferences() == null ||
                user.getPreferences().favoriteGenres() == null ||
                user.getPreferences().favoriteGenres().isEmpty()
        ) {
            return 0;
        }

        Set<Genre> favouriteUserGenres = user.getPreferences().favoriteGenres();

        int matchCount = 0;

        for (Track track : tracks) {
            if (favouriteUserGenres.contains(track.getGenre())) {
                matchCount++;
            }
        }
        
        return matchCount;
    }
}
