package org.maksgir.generator.track.abs;

import org.maksgir.dao.domain.Track;
import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.records.TrackMetadata;
import org.maksgir.factory.TrackFactory;
import org.maksgir.factory.dto.TrackRequest;
import org.maksgir.generator.track.TrackGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public abstract class ATrackGenerator implements TrackGenerator {

    protected final TrackFactory trackFactory;
    protected final Random random = new Random();

    // Длительность, даты выпуска и метаданные
    protected static final int MIN_DURATION = 120;
    protected static final int MAX_DURATION = 420;

    protected static final int MIN_YEAR = 1970;
    protected static final int MAX_YEAR = 2024;
    protected static final int MIN_MONTH = 1;
    protected static final int MAX_MONTH = 12;
    protected static final int MIN_DAY = 1;
    protected static final int MAX_DAY = 28;

    protected static final int MIN_TRACK_NUMBER = 1;
    protected static final int MAX_TRACK_NUMBER = 15;

    protected static final int MAX_FEATURED_ARTISTS = 3;

    protected ATrackGenerator(TrackFactory trackFactory) {
        this.trackFactory = trackFactory;
    }

    @Override
    public final Track generate() {
        TrackRequest request = new TrackRequest(
                UUID.randomUUID().toString(),
                generateTitle(),
                generateArtistName(),
                generateDuration(),
                getRandomGenre(),
                generateReleaseDate(),
                generateTrackMetadata(),
                generateFeaturedArtists()
        );
        return trackFactory.create(request);
    }

    @Override
    public final List<Track> generate(int count) {
        List<Track> tracks = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            tracks.add(generate());
        }
        return tracks;
    }

    protected int generateDuration() {
        return MIN_DURATION + random.nextInt(MAX_DURATION - MIN_DURATION);
    }

    protected Genre getRandomGenre() {
        Genre[] genres = Genre.values();
        return genres[random.nextInt(genres.length)];
    }

    protected LocalDate generateReleaseDate() {
        int year = MIN_YEAR + random.nextInt(MAX_YEAR - MIN_YEAR);
        int month = MIN_MONTH + random.nextInt(MAX_MONTH - MIN_MONTH + 1);
        int day = MIN_DAY + random.nextInt(MAX_DAY - MIN_DAY + 1);
        return LocalDate.of(year, month, day);
    }

    protected TrackMetadata generateTrackMetadata() {
        return new TrackMetadata(
                generateAlbumName(),
                generateRecordLabel(),
                MIN_TRACK_NUMBER + random.nextInt(MAX_TRACK_NUMBER - MIN_TRACK_NUMBER + 1),
                random.nextDouble(),
                generateLanguage()
        );
    }

    protected List<String> generateFeaturedArtists() {
        Set<String> featured = new HashSet<>();
        int count = random.nextInt(MAX_FEATURED_ARTISTS);
        for (int i = 0; i < count; i++) {
            featured.add(generateFeaturedArtist());
        }
        return new ArrayList<>(featured);
    }

    // Hooks
    protected abstract String generateTitle();
    protected abstract String generateArtistName();
    protected abstract String generateAlbumName();
    protected abstract String generateRecordLabel();
    protected abstract String generateLanguage();
    protected abstract String generateFeaturedArtist();
}


