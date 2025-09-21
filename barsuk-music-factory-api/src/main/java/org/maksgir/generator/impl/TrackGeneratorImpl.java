package org.maksgir.generator.impl;

import org.maksgir.catalog.MusicCatalog;
import org.maksgir.dao.domain.Track;
import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.records.TrackMetadata;
import org.maksgir.factory.TrackFactory;
import org.maksgir.factory.dto.TrackRequest;
import org.maksgir.generator.TrackGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class TrackGeneratorImpl implements TrackGenerator {
    
    private final TrackFactory trackFactory;
    private final Random random;
    
    // Константы длительности в секундах
    private static final int MIN_DURATION = 120;
    private static final int MAX_DURATION = 420;
    
    // Константы даты выпуска трека
    private static final int MIN_YEAR = 1970;
    private static final int MAX_YEAR = 2024;
    private static final int MIN_MONTH = 1;
    private static final int MAX_MONTH = 12;
    private static final int MIN_DAY = 1;
    private static final int MAX_DAY = 28;
    
    // Константы для метаданных
    private static final int MIN_TRACK_NUMBER = 1;
    private static final int MAX_TRACK_NUMBER = 15;
    
    // Фиты на треке
    private static final int MAX_FEATURED_ARTISTS = 3;
    
    public TrackGeneratorImpl(TrackFactory trackFactory) {
        this.trackFactory = trackFactory;
        this.random = new Random();
    }
    
    @Override
    public Track generate() {
        TrackRequest request = new TrackRequest(
            UUID.randomUUID().toString(),
            getRandomTrackTitle(),
            getRandomArtistName(),
            generateDuration(),
            getRandomGenre(),
            generateReleaseDate(),
            generateTrackMetadata(),
            generateFeaturedArtists()
        );
        
        return trackFactory.create(request);
    }
    
    @Override
    public List<Track> generate(int count) {
        List<Track> tracks = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            tracks.add(generate());
        }
        return tracks;
    }
    
    private String getRandomTrackTitle() {
        return MusicCatalog.TRACK_TITLES[random.nextInt(MusicCatalog.TRACK_TITLES.length)];
    }
    
    private String getRandomArtistName() {
        return MusicCatalog.ARTIST_NAMES[random.nextInt(MusicCatalog.ARTIST_NAMES.length)];
    }
    
    private int generateDuration() {
        return MIN_DURATION + random.nextInt(MAX_DURATION - MIN_DURATION);
    }
    
    private Genre getRandomGenre() {
        Genre[] genres = Genre.values();
        return genres[random.nextInt(genres.length)];
    }
    
    private LocalDate generateReleaseDate() {
        int year = MIN_YEAR + random.nextInt(MAX_YEAR - MIN_YEAR);
        int month = MIN_MONTH + random.nextInt(MAX_MONTH - MIN_MONTH + 1);
        int day = MIN_DAY + random.nextInt(MAX_DAY - MIN_DAY + 1);
        return LocalDate.of(year, month, day);
    }
    
    private TrackMetadata generateTrackMetadata() {
        return new TrackMetadata(
            MusicCatalog.ALBUM_NAMES[random.nextInt(MusicCatalog.ALBUM_NAMES.length)],
            MusicCatalog.LABELS[random.nextInt(MusicCatalog.LABELS.length)],
            MIN_TRACK_NUMBER + random.nextInt(MAX_TRACK_NUMBER - MIN_TRACK_NUMBER + 1),
            random.nextDouble(),
            MusicCatalog.LANGUAGES[random.nextInt(MusicCatalog.LANGUAGES.length)]
        );
    }
    
    private List<String> generateFeaturedArtists() {
        List<String> featured = new ArrayList<>();
        int count = random.nextInt(MAX_FEATURED_ARTISTS);
        for (int i = 0; i < count; i++) {
            String artist = MusicCatalog.ARTIST_NAMES[random.nextInt(MusicCatalog.ARTIST_NAMES.length)];
            if (!featured.contains(artist)) {
                featured.add(artist);
            }
        }
        return featured;
    }
}
