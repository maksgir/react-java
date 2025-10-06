package org.maksgir.service;

import org.maksgir.dao.domain.Track;
import org.maksgir.generator.track.TrackGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Lazily initialized in-memory catalog of tracks to avoid repeated generation and ensure reuse.
 */
public class TrackCatalogService {

    private static final int DEFAULT_CAPACITY = 100;

    private final TrackGenerator trackGenerator;
    private final int capacity;
    private final Random random;

    private List<Track> cache;

    public TrackCatalogService(TrackGenerator trackGenerator) {
        this(trackGenerator, DEFAULT_CAPACITY);
    }

    public TrackCatalogService(TrackGenerator trackGenerator, int capacity) {
        this.trackGenerator = trackGenerator;
        this.capacity = capacity;
        this.random = new Random();
    }

    public synchronized Track getRandomTrack() {
        ensureInitialized();
        return cache.get(random.nextInt(cache.size()));
    }

    public synchronized List<Track> getAllTracks() {
        ensureInitialized();
        return Collections.unmodifiableList(cache);
    }

    private void ensureInitialized() {
        if (cache == null || cache.isEmpty()) {
            cache = new ArrayList<>(capacity);
            cache.addAll(trackGenerator.generate(capacity));
        }
    }
}


