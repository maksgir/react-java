package org.maksgir.generator.playback.impl;

import org.maksgir.service.TrackCatalogService;
import org.maksgir.catalog.UserCatalog;
import org.maksgir.service.UserCatalogService;
import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.enums.DeviceType;
import org.maksgir.factory.PlaybackEventFactory;
import org.maksgir.factory.dto.PlaybackEventRequest;
import org.maksgir.generator.playback.PlaybackEventGenerator;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class PlaybackEventGeneratorImpl implements PlaybackEventGenerator {
    
    private final PlaybackEventFactory playbackEventFactory;
    private final TrackCatalogService trackCatalog;
    private final UserCatalogService userCatalog;
    private final Random random;
    
    // Даты сессии
    private static final int MIN_SESSION_YEAR = 2020;
    private static final int MAX_SESSION_YEAR = 2025;
    private static final int MIN_MONTH = 1;
    private static final int MAX_MONTH = 12;
    private static final int MIN_DAY = 1;
    private static final int MAX_DAY = 28;
    private static final int MIN_HOUR = 0;
    private static final int MAX_HOUR = 23;
    private static final int MIN_MINUTE = 0;
    private static final int MAX_MINUTE = 59;
    
    // Длительность сессии (в минутах)
    private static final int MIN_SESSION_DURATION = 15;
    private static final int MAX_SESSION_DURATION = 195;
    
    
    // Треки сессии
    private static final int MIN_RELATED_TRACKS = 1;
    private static final int MAX_RELATED_TRACKS = 50;
    
    // Уровень громкости
    private static final double MIN_VOLUME_LEVEL = 0.1;
    private static final double MAX_VOLUME_LEVEL = 1.0;
    
    public PlaybackEventGeneratorImpl(PlaybackEventFactory playbackEventFactory,
                                     TrackCatalogService trackCatalog,
                                     UserCatalogService userCatalog) {
        this.playbackEventFactory = playbackEventFactory;
        this.trackCatalog = trackCatalog;
        this.userCatalog = userCatalog;
        this.random = new Random();
    }
    
    @Override
    public PlaybackEvent generate() {
        LocalDateTime sessionStart = generateSessionStart();
        LocalDateTime sessionEnd = generateSessionEnd(sessionStart);
        
        PlaybackEventRequest request = new PlaybackEventRequest(
            UUID.randomUUID().toString(),
            calculatePlaybackDuration(sessionStart, sessionEnd),
            sessionStart,
            sessionEnd,
            generateRelatedTracks(),
            userCatalog.getRandomUser(),
            getRandomDeviceType(),
            getRandomLocation(),
            generateVolumeLevel(),
            random.nextBoolean()
        );
        
        return playbackEventFactory.create(request);
    }
    
    @Override
    public List<PlaybackEvent> generate(int count) {
        List<PlaybackEvent> events = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            events.add(generate());
        }
        return events;
    }
    
    private LocalDateTime generateSessionStart() {
        int year = MIN_SESSION_YEAR + random.nextInt(MAX_SESSION_YEAR - MIN_SESSION_YEAR);
        int month = MIN_MONTH + random.nextInt(MAX_MONTH - MIN_MONTH + 1);
        int day = MIN_DAY + random.nextInt(MAX_DAY - MIN_DAY + 1);
        int hour = MIN_HOUR + random.nextInt(MAX_HOUR - MIN_HOUR + 1);
        int minute = MIN_MINUTE + random.nextInt(MAX_MINUTE - MIN_MINUTE + 1);
        
        return LocalDateTime.of(year, month, day, hour, minute);
    }
    
    private LocalDateTime generateSessionEnd(LocalDateTime sessionStart) {
        int durationMinutes = MIN_SESSION_DURATION + random.nextInt(MAX_SESSION_DURATION - MIN_SESSION_DURATION);
        return sessionStart.plusMinutes(durationMinutes);
    }
    
    private int calculatePlaybackDuration(LocalDateTime sessionStart, LocalDateTime sessionEnd) {
        return (int) Duration.between(sessionStart, sessionEnd).getSeconds();
    }
    
    private List<Track> generateRelatedTracks() {
        List<Track> tracks = new ArrayList<>();
        int count = MIN_RELATED_TRACKS + random.nextInt(MAX_RELATED_TRACKS - MIN_RELATED_TRACKS + 1);
        for (int i = 0; i < count; i++) {
            tracks.add(trackCatalog.getRandomTrack());
        }
        return tracks;
    }
    
    private DeviceType getRandomDeviceType() {
        DeviceType[] types = DeviceType.values();
        return types[random.nextInt(types.length)];
    }
    
    private String getRandomLocation() {
        return UserCatalog.LOCATIONS[random.nextInt(UserCatalog.LOCATIONS.length)];
    }
    
    private double generateVolumeLevel() {
        return MIN_VOLUME_LEVEL + random.nextDouble() * (MAX_VOLUME_LEVEL - MIN_VOLUME_LEVEL);
    }
}
