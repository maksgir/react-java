package org.maksgir.factory.dto;

import org.maksgir.dao.domain.Track;
import org.maksgir.dao.domain.User;
import org.maksgir.dao.enums.DeviceType;

import java.time.LocalDateTime;
import java.util.List;

public record PlaybackEventRequest(
    String eventId,
    int playbackDuration,
    LocalDateTime sessionStart,
    LocalDateTime sessionEnd,
    List<Track> relatedTracks,
    User user,
    DeviceType deviceType,
    String location,
    double volumeLevel,
    boolean isOffline
) {
}
