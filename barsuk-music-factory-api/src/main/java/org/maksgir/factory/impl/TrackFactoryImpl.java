package org.maksgir.factory.impl;

import org.maksgir.dao.domain.Track;
import org.maksgir.factory.TrackFactory;
import org.maksgir.factory.dto.TrackRequest;

public class TrackFactoryImpl implements TrackFactory {
    
    @Override
    public Track create(TrackRequest request) {
        Track track = new Track();
        track.setId(request.id());
        track.setTitle(request.title());
        track.setArtistName(request.artistName());
        track.setDuration(request.duration());
        track.setGenre(request.genre());
        track.setReleaseDate(request.releaseDate());
        track.setMetadata(request.metadata());
        track.setFeaturedArtists(request.featuredArtists());
        return track;
    }
}
