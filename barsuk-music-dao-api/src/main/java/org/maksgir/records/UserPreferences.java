package org.maksgir.records;

import org.maksgir.enums.AudioQuality;
import org.maksgir.enums.Genre;
import org.maksgir.enums.Theme;

import java.util.List;

public record UserPreferences(
    AudioQuality audioQuality,
    boolean autoplay,
    Theme theme,
    List<String> blockedArtists,
    List<Genre> favoriteGenres
) {
}
