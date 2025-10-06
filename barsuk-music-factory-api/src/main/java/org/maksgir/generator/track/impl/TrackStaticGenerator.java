package org.maksgir.generator.track.impl;

import org.maksgir.catalog.MusicCatalog;
import org.maksgir.factory.TrackFactory;
import org.maksgir.generator.track.abs.ATrackGenerator;

public class TrackStaticGenerator extends ATrackGenerator {

    public TrackStaticGenerator(TrackFactory trackFactory) {
        super(trackFactory);
    }

    @Override
    protected String generateTitle() {
        return MusicCatalog.TRACK_TITLES[random.nextInt(MusicCatalog.TRACK_TITLES.length)];
    }

    @Override
    protected String generateArtistName() {
        return MusicCatalog.ARTIST_NAMES[random.nextInt(MusicCatalog.ARTIST_NAMES.length)];
    }

    @Override
    protected String generateAlbumName() {
        return MusicCatalog.ALBUM_NAMES[random.nextInt(MusicCatalog.ALBUM_NAMES.length)];
    }

    @Override
    protected String generateRecordLabel() {
        return MusicCatalog.LABELS[random.nextInt(MusicCatalog.LABELS.length)];
    }

    @Override
    protected String generateLanguage() {
        return MusicCatalog.LANGUAGES[random.nextInt(MusicCatalog.LANGUAGES.length)];
    }

    @Override
    protected String generateFeaturedArtist() {
        return MusicCatalog.ARTIST_NAMES[random.nextInt(MusicCatalog.ARTIST_NAMES.length)];
    }
}
