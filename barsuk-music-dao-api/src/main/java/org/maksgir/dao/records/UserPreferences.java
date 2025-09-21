package org.maksgir.dao.records;

import org.maksgir.dao.enums.AudioQuality;
import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.enums.Theme;

import java.util.Set;

public record UserPreferences(
    AudioQuality audioQuality,
    boolean autoplay,
    Theme theme,
    Set<String> blockedArtists,
    Set<Genre> favoriteGenres
) {
}
