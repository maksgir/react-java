package org.maksgir.factory.dto;

import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.records.TrackMetadata;

import java.time.LocalDate;
import java.util.List;

public record TrackRequest(
    String id,
    String title,
    String artistName,
    int duration, // s
    Genre genre,
    LocalDate releaseDate,
    TrackMetadata metadata,
    List<String> featuredArtists
) {
}
