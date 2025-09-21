package org.maksgir.analytics.service.impl;

import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.domain.User;
import org.maksgir.dao.enums.*;
import org.maksgir.dao.records.TrackMetadata;
import org.maksgir.dao.records.UserPreferences;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public abstract class BaseRecommendationAnalyzerTest {
    
    protected List<PlaybackEvent> createTestData() {
        List<PlaybackEvent> events = new ArrayList<>();
        
        // FREE пользователь: любит ROCK, POP
        User freeUser = createUser("free_user", SubscriptionType.FREE, 
            Set.of(Genre.ROCK, Genre.POP));
        
        // PREMIUM пользователь: любит ELECTRONIC, HIP_HOP
        User premiumUser = createUser("premium_user", SubscriptionType.PREMIUM, 
            Set.of(Genre.ELECTRONIC, Genre.HIP_HOP));
        
        // Событие 1: FREE пользователь слушает [ROCK, JAZZ, POP, CLASSICAL]
        // Ожидаем: 2 совпадения из 4 треков = 0.5
        events.add(createPlaybackEvent("event1", freeUser, 
            Arrays.asList(
                createTrack("track1", "Rock Song", Genre.ROCK),
                createTrack("track2", "Jazz Song", Genre.JAZZ),
                createTrack("track3", "Pop Song", Genre.POP),
                createTrack("track4", "Classical Song", Genre.CLASSICAL)
            )));
        
        // Событие 2: PREMIUM пользователь слушает [ELECTRONIC, ROCK, HIP_HOP]
        // Ожидаем: 2 совпадения из 3 треков = 0.67
        events.add(createPlaybackEvent("event2", premiumUser, 
            Arrays.asList(
                createTrack("track5", "Electronic Song", Genre.ELECTRONIC),
                createTrack("track6", "Rock Song 2", Genre.ROCK),
                createTrack("track7", "Hip Hop Song", Genre.HIP_HOP)
            )));
        
        // Событие 3: FREE пользователь слушает [JAZZ, CLASSICAL]
        // Ожидаем: 0 совпадений из 2 треков = 0.0
        events.add(createPlaybackEvent("event3", freeUser, 
            Arrays.asList(
                createTrack("track8", "Jazz Song 2", Genre.JAZZ),
                createTrack("track9", "Classical Song 2", Genre.CLASSICAL)
            )));
        
        // Событие 4: PREMIUM пользователь слушает [ELECTRONIC, ELECTRONIC, ELECTRONIC]
        // Ожидаем: 3 совпадения из 3 треков = 1.0
        events.add(createPlaybackEvent("event4", premiumUser, 
            Arrays.asList(
                createTrack("track10", "Electronic Song 2", Genre.ELECTRONIC),
                createTrack("track11", "Electronic Song 3", Genre.ELECTRONIC),
                createTrack("track12", "Electronic Song 4", Genre.ELECTRONIC)
            )));
        
        return events;
    }
    
    protected User createUser(String id, SubscriptionType subscriptionType, Set<Genre> favoriteGenres) {
        UserPreferences preferences = new UserPreferences(
            AudioQuality.HIGH,
            true,
            Theme.DARK,
            Set.of("BlockedArtist1", "BlockedArtist2"),
            favoriteGenres
        );
        
        return new User(
            id,
            "user_" + id,
            LocalDate.of(2020, 1, 1),
            subscriptionType,
            preferences,
            "USA",
            25
        );
    }
    
    protected Track createTrack(String id, String title, Genre genre) {
        TrackMetadata metadata = new TrackMetadata(
            "Album " + id,
            "Label " + id,
            1,
            0.8,
            "English"
        );
        
        return new Track(
            id,
            title,
            "Artist " + id,
            180, // 3 минуты
            genre,
            LocalDate.of(2020, 1, 1),
            metadata,
            Arrays.asList("Featured Artist 1", "Featured Artist 2")
        );
    }
    
    protected PlaybackEvent createPlaybackEvent(String eventId, User user, List<Track> tracks) {
        LocalDateTime now = LocalDateTime.now();
        return new PlaybackEvent(
            1800, // 30 минут
            eventId,
            now,
            now.plusMinutes(30),
            tracks,
            user,
            DeviceType.MOBILE,
            "New York",
            0.8,
            false
        );
    }
    
    protected Map<SubscriptionType, Double> getExpectedResults() {
        Map<SubscriptionType, Double> expected = new HashMap<>();
        
        // FREE пользователь:
        // Событие 1: 2 совпадения из 4 треков = 0.5
        // Событие 3: 0 совпадений из 2 треков = 0.0
        // Итого: (2 + 0) / (4 + 2) = 2/6 = 0.33
        expected.put(SubscriptionType.FREE, 2.0 / 6.0);
        
        // PREMIUM пользователь:
        // Событие 2: 2 совпадения из 3 треков = 0.67
        // Событие 4: 3 совпадения из 3 треков = 1.0
        // Итого: (2 + 3) / (3 + 3) = 5/6 = 0.83
        expected.put(SubscriptionType.PREMIUM, 5.0 / 6.0);
        
        return expected;
    }
}
