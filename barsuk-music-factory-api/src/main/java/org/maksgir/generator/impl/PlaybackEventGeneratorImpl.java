package org.maksgir.generator.impl;

import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.domain.User;
import org.maksgir.dao.enums.DeviceType;
import org.maksgir.factory.PlaybackEventFactory;
import org.maksgir.factory.dto.PlaybackEventRequest;
import org.maksgir.generator.PlaybackEventGenerator;
import org.maksgir.generator.TrackGenerator;
import org.maksgir.generator.UserGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class PlaybackEventGeneratorImpl implements PlaybackEventGenerator {
    
    private final PlaybackEventFactory playbackEventFactory;
    private final TrackGenerator trackGenerator;
    private final UserGenerator userGenerator;
    private final Random random;
    
    private static final String[] LOCATIONS = {
        "New York", "London", "Berlin", "Paris", "Tokyo", "Sydney", "Toronto", "Madrid",
        "Rome", "Amsterdam", "Vienna", "Prague", "Barcelona", "Moscow", "Seoul"
    };
    
    public PlaybackEventGeneratorImpl(PlaybackEventFactory playbackEventFactory,
                                    TrackGenerator trackGenerator,
                                    UserGenerator userGenerator) {
        this.playbackEventFactory = playbackEventFactory;
        this.trackGenerator = trackGenerator;
        this.userGenerator = userGenerator;
        this.random = new Random();
    }
    
    @Override
    public PlaybackEvent generate() {
        LocalDateTime sessionStart = generateSessionStart();
        LocalDateTime sessionEnd = generateSessionEnd(sessionStart);
        
        PlaybackEventRequest request = new PlaybackEventRequest(
            UUID.randomUUID().toString(),
            generatePlaybackDuration(),
            sessionStart,
            sessionEnd,
            generateRelatedTracks(),
            userGenerator.generate(),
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
        int year = 2023;
        int month = 1 + random.nextInt(12);
        int day = 1 + random.nextInt(28);
        int hour = random.nextInt(24);
        int minute = random.nextInt(60);
        
        return LocalDateTime.of(year, month, day, hour, minute);
    }
    
    private LocalDateTime generateSessionEnd(LocalDateTime sessionStart) {
        int durationMinutes = 15 + random.nextInt(180);
        return sessionStart.plusMinutes(durationMinutes);
    }
    
    private int generatePlaybackDuration() {
        return 300 + random.nextInt(7200);
    }
    
    private List<Track> generateRelatedTracks() {
        List<Track> tracks = new ArrayList<>();
        int count = 1 + random.nextInt(10);
        for (int i = 0; i < count; i++) {
            tracks.add(trackGenerator.generate());
        }
        return tracks;
    }
    
    private DeviceType getRandomDeviceType() {
        DeviceType[] types = DeviceType.values();
        return types[random.nextInt(types.length)];
    }
    
    private String getRandomLocation() {
        return LOCATIONS[random.nextInt(LOCATIONS.length)];
    }
    
    private double generateVolumeLevel() {
        return 0.1 + random.nextDouble() * 0.9;
    }
}
