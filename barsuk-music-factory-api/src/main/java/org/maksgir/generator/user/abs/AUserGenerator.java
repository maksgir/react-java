package org.maksgir.generator.user.abs;

import org.maksgir.dao.domain.User;
import org.maksgir.dao.enums.AudioQuality;
import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.enums.SubscriptionType;
import org.maksgir.dao.enums.Theme;
import org.maksgir.dao.records.UserPreferences;
import org.maksgir.factory.UserFactory;
import org.maksgir.factory.dto.UserRequest;
import org.maksgir.generator.user.UserGenerator;

import java.time.LocalDate;
import java.util.*;

public abstract class AUserGenerator implements UserGenerator {

    protected final UserFactory userFactory;
    protected final Random random = new Random();

    // Регистрационные данные
    protected static final int MIN_REGISTRATION_YEAR = 2020;
    protected static final int MAX_REGISTRATION_YEAR = 2025;
    protected static final int MIN_MONTH = 1;
    protected static final int MAX_MONTH = 12;
    protected static final int MIN_DAY = 1;
    protected static final int MAX_DAY = 28;

    // Предпочтения пользака
    protected static final int MAX_BLOCKED_ARTISTS = 3;
    protected static final int MIN_FAVORITE_GENRES = 1;
    protected static final int MAX_FAVORITE_GENRES = 5;

    // Возраст
    protected static final int MIN_AGE = 12;
    protected static final int MAX_AGE = 77;

    protected AUserGenerator(UserFactory userFactory) {
        this.userFactory = userFactory;
    }

    @Override
    public final User generate() {
        UserRequest request = new UserRequest(
                UUID.randomUUID().toString(),
                generateUsername(),
                generateRegistrationDate(),
                getRandomSubscriptionType(),
                new UserPreferences(
                        getRandomAudioQuality(),
                        random.nextBoolean(),
                        getRandomTheme(),
                        generateBlockedArtists(),
                        generateFavoriteGenres()
                ),
                generateCountry(),
                generateAge()
        );
        return userFactory.create(request);
    }

    @Override
    public final List<User> generate(int count) {
        List<User> users = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            users.add(generate());
        }
        return users;
    }

    protected LocalDate generateRegistrationDate() {
        int year = MIN_REGISTRATION_YEAR + random.nextInt(MAX_REGISTRATION_YEAR - MIN_REGISTRATION_YEAR + 1);
        int month = MIN_MONTH + random.nextInt(MAX_MONTH - MIN_MONTH + 1);
        int day = MIN_DAY + random.nextInt(MAX_DAY - MIN_DAY + 1);
        return LocalDate.of(year, month, day);
    }

    protected SubscriptionType getRandomSubscriptionType() {
        SubscriptionType[] types = SubscriptionType.values();
        return types[random.nextInt(types.length)];
    }

    protected AudioQuality getRandomAudioQuality() {
        AudioQuality[] qualities = AudioQuality.values();
        return qualities[random.nextInt(qualities.length)];
    }

    protected Theme getRandomTheme() {
        Theme[] themes = Theme.values();
        return themes[random.nextInt(themes.length)];
    }

    protected Set<Genre> generateFavoriteGenres() {
        Set<Genre> favorites = new HashSet<>();
        int count = MIN_FAVORITE_GENRES + random.nextInt(MAX_FAVORITE_GENRES - MIN_FAVORITE_GENRES + 1);
        Genre[] allGenres = Genre.values();
        for (int i = 0; i < count; i++) {
            favorites.add(allGenres[random.nextInt(allGenres.length)]);
        }
        return favorites;
    }

    protected int generateAge() {
        return MIN_AGE + random.nextInt(MAX_AGE - MIN_AGE + 1);
    }

    protected Set<String> generateBlockedArtists() {
        Set<String> blocked = new HashSet<>();
        if (random.nextBoolean()) {
            int count = random.nextInt(MAX_BLOCKED_ARTISTS);
            for (int i = 0; i < count; i++) {
                blocked.add(randomBlockedArtist());
            }
        }
        return blocked;
    }

    protected abstract String generateUsername();
    protected abstract String generateCountry();
    protected abstract String randomBlockedArtist();
}

