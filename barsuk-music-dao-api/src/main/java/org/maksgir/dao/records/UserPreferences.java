package org.maksgir.dao.records;

import org.maksgir.dao.enums.AudioQuality;
import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.enums.Theme;

import java.util.List;

public record UserPreferences(
    AudioQuality audioQuality,
    boolean autoplay,
    Theme theme,
    List<String> blockedArtists,
    List<Genre> favoriteGenres
) {
}
