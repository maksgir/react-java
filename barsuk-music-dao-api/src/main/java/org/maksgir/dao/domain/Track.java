package org.maksgir.dao.domain;

import org.maksgir.dao.records.TrackMetadata;
import org.maksgir.dao.enums.Genre;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class Track {
    private String id;
    private String title;
    private String artistName;
    private int duration; //s
    private Genre genre;
    private LocalDate releaseDate;
    private TrackMetadata metadata;
    private List<String> featuredArtists;

    public Track() {
    }

    public Track(String id, String title, String artistName, int duration, Genre genre, 
                 LocalDate releaseDate, TrackMetadata metadata, List<String> featuredArtists) {
        this.id = id;
        this.title = title;
        this.artistName = artistName;
        this.duration = duration;
        this.genre = genre;
        this.releaseDate = releaseDate;
        this.metadata = metadata;
        this.featuredArtists = featuredArtists;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtistName() {
        return artistName;
    }

    public void setArtistName(String artistName) {
        this.artistName = artistName;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public Genre getGenre() {
        return genre;
    }

    public Genre getGenre(long delay) {
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public TrackMetadata getMetadata() {
        return metadata;
    }

    public void setMetadata(TrackMetadata metadata) {
        this.metadata = metadata;
    }

    public List<String> getFeaturedArtists() {
        return featuredArtists;
    }

    public void setFeaturedArtists(List<String> featuredArtists) {
        this.featuredArtists = featuredArtists;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Track track = (Track) o;
        return Objects.equals(id, track.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Track{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", artistName='" + artistName + '\'' +
                ", duration=" + duration +
                ", genre=" + genre +
                ", releaseDate=" + releaseDate +
                '}';
    }
}
