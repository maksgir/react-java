package org.maksgir.records;

public record TrackMetadata(
    String albumName,
    String label,
    int trackNumber,
    double popularity,
    String language
) {
}
