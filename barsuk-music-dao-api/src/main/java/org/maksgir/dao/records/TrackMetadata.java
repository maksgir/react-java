package org.maksgir.dao.records;

public record TrackMetadata(
    String albumName,
    String label,
    int trackNumber,
    double popularity,
    String language
) {
}
