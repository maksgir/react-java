package org.maksgir.dao.domain;

import org.maksgir.dao.enums.DeviceType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Сессия прослушивания пользователя в стриминговой платформе
 */
public class PlaybackEvent {
    private String eventId;
    private int playbackDuration; // s
    private LocalDateTime sessionStart;
    private LocalDateTime sessionEnd;
    private List<Track> relatedTracks;
    private User user;
    private DeviceType deviceType;
    private String location;
    private double volumeLevel;
    private boolean isOffline;

    public PlaybackEvent() {
    }

    public PlaybackEvent(int playbackDuration, String eventId, LocalDateTime sessionStart, 
                        LocalDateTime sessionEnd, List<Track> relatedTracks, User user, 
                        DeviceType deviceType, String location,
                        double volumeLevel, boolean isOffline) {
        this.playbackDuration = playbackDuration;
        this.eventId = eventId;
        this.sessionStart = sessionStart;
        this.sessionEnd = sessionEnd;
        this.relatedTracks = relatedTracks;
        this.user = user;
        this.deviceType = deviceType;
        this.location = location;
        this.volumeLevel = volumeLevel;
        this.isOffline = isOffline;
    }

    public int getPlaybackDuration() {
        return playbackDuration;
    }

    public void setPlaybackDuration(int playbackDuration) {
        this.playbackDuration = playbackDuration;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public LocalDateTime getSessionStart() {
        return sessionStart;
    }

    public void setSessionStart(LocalDateTime sessionStart) {
        this.sessionStart = sessionStart;
    }

    public LocalDateTime getSessionEnd() {
        return sessionEnd;
    }

    public void setSessionEnd(LocalDateTime sessionEnd) {
        this.sessionEnd = sessionEnd;
    }


    public List<Track> getRelatedTracks() {
        return relatedTracks;
    }

    public void setRelatedTracks(List<Track> relatedTracks) {
        this.relatedTracks = relatedTracks;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
    
    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getVolumeLevel() {
        return volumeLevel;
    }

    public void setVolumeLevel(double volumeLevel) {
        this.volumeLevel = volumeLevel;
    }

    public boolean isOffline() {
        return isOffline;
    }

    public void setOffline(boolean offline) {
        isOffline = offline;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlaybackEvent that = (PlaybackEvent) o;
        return Objects.equals(eventId, that.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }

    @Override
    public String toString() {
        return "PlaybackEvent{" +
                "playbackDuration=" + playbackDuration +
                ", eventId='" + eventId + '\'' +
                ", sessionStart=" + sessionStart +
                ", sessionEnd=" + sessionEnd +
                ", deviceType=" + deviceType +
                ", location='" + location + '\'' +
                ", isOffline=" + isOffline +
                '}';
    }
}
