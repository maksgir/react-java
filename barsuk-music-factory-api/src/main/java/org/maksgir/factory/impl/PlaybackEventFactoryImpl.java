package org.maksgir.factory.impl;

import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.factory.PlaybackEventFactory;
import org.maksgir.factory.dto.PlaybackEventRequest;

public class PlaybackEventFactoryImpl implements PlaybackEventFactory {
    
    @Override
    public PlaybackEvent create(PlaybackEventRequest request) {
        PlaybackEvent event = new PlaybackEvent();
        event.setEventId(request.eventId());
        event.setPlaybackDuration(request.playbackDuration());
        event.setSessionStart(request.sessionStart());
        event.setSessionEnd(request.sessionEnd());
        event.setRelatedTracks(request.relatedTracks());
        event.setUser(request.user());
        event.setDeviceType(request.deviceType());
        event.setLocation(request.location());
        event.setVolumeLevel(request.volumeLevel());
        event.setOffline(request.isOffline());
        return event;
    }
}
