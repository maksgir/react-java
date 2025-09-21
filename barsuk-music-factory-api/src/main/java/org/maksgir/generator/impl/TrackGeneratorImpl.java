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
        return 120 + random.nextInt(300);
    }
    
    private Genre getRandomGenre() {
        Genre[] genres = Genre.values();
        return genres[random.nextInt(genres.length)];
    }
    
    private LocalDate generateReleaseDate() {
        int year = 1970 + random.nextInt(55);
        int month = 1 + random.nextInt(12);
        int day = 1 + random.nextInt(28);
        return LocalDate.of(year, month, day);
    }
    
    private TrackMetadata generateTrackMetadata() {
        return new TrackMetadata(
            MusicCatalog.ALBUM_NAMES[random.nextInt(MusicCatalog.ALBUM_NAMES.length)],
            MusicCatalog.LABELS[random.nextInt(MusicCatalog.LABELS.length)],
            1 + random.nextInt(15),
            random.nextDouble(),
            MusicCatalog.LANGUAGES[random.nextInt(MusicCatalog.LANGUAGES.length)]
        );
    }
    
    private List<String> generateFeaturedArtists() {
        List<String> featured = new ArrayList<>();
        int count = random.nextInt(3);
        for (int i = 0; i < count; i++) {
            String artist = MusicCatalog.ARTIST_NAMES[random.nextInt(MusicCatalog.ARTIST_NAMES.length)];
            if (!featured.contains(artist)) {
                featured.add(artist);
            }
        }
        return featured;
    }
}
