package org.maksgir.generator.impl;

import org.maksgir.catalog.UserCatalog;
import org.maksgir.dao.domain.User;
import org.maksgir.dao.enums.AudioQuality;
import org.maksgir.dao.enums.Genre;
import org.maksgir.dao.enums.SubscriptionType;
import org.maksgir.dao.enums.Theme;
import org.maksgir.dao.records.UserPreferences;
import org.maksgir.factory.UserFactory;
import org.maksgir.factory.dto.UserRequest;
import org.maksgir.generator.UserGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class UserGeneratorImpl implements UserGenerator {
    
    private final UserFactory userFactory;
    private final Random random;
    
    // Юзернейм
    private static final int MAX_USERNAME_SUFFIX = 100;
    
    // Дата регистрации
    private static final int MIN_REGISTRATION_YEAR = 2020;
    private static final int MAX_REGISTRATION_YEAR = 2025;
    private static final int MIN_MONTH = 1;
    private static final int MAX_MONTH = 12;
    private static final int MIN_DAY = 1;
    private static final int MAX_DAY = 28;
    
    // Блок артисты
    private static final int MAX_BLOCKED_ARTISTS = 3;
    
    // Любимые жарны
    private static final int MIN_FAVORITE_GENRES = 1;
    private static final int MAX_FAVORITE_GENRES = 5;
    
    // Возраст
    private static final int MIN_AGE = 12;
    private static final int MAX_AGE = 77;
    
    public UserGeneratorImpl(UserFactory userFactory) {
        this.userFactory = userFactory;
        this.random = new Random();
    }
    
    @Override
    public User generate() {
        UserRequest request = new UserRequest(
            UUID.randomUUID().toString(),
            getRandomUsername(),
            generateRegistrationDate(),
            getRandomSubscriptionType(),
            generateUserPreferences(),
            getRandomCountry(),
            generateAge()
        );
        
        return userFactory.create(request);
    }
    
    @Override
    public List<User> generate(int count) {
        List<User> users = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            users.add(generate());
        }
        return users;
    }
    
    private String getRandomUsername() {
        return UserCatalog.USERNAMES[random.nextInt(UserCatalog.USERNAMES.length)] + random.nextInt(MAX_USERNAME_SUFFIX);
    }
    
    private LocalDate generateRegistrationDate() {
        int year = MIN_REGISTRATION_YEAR + random.nextInt(MAX_REGISTRATION_YEAR - MIN_REGISTRATION_YEAR + 1);
        int month = MIN_MONTH + random.nextInt(MAX_MONTH - MIN_MONTH + 1);
        int day = MIN_DAY + random.nextInt(MAX_DAY - MIN_DAY + 1);
        return LocalDate.of(year, month, day);
    }
    
    private SubscriptionType getRandomSubscriptionType() {
        SubscriptionType[] types = SubscriptionType.values();
        return types[random.nextInt(types.length)];
    }
    
    private UserPreferences generateUserPreferences() {
        return new UserPreferences(
            getRandomAudioQuality(),
            random.nextBoolean(),
            getRandomTheme(),
            generateBlockedArtists(),
            generateFavoriteGenres()
        );
    }
    
    private AudioQuality getRandomAudioQuality() {
        AudioQuality[] qualities = AudioQuality.values();
        return qualities[random.nextInt(qualities.length)];
    }
    
    private Theme getRandomTheme() {
        Theme[] themes = Theme.values();
        return themes[random.nextInt(themes.length)];
    }
    
    private List<String> generateBlockedArtists() {
        List<String> blocked = new ArrayList<>();
        if (random.nextBoolean()) {
            int count = random.nextInt(MAX_BLOCKED_ARTISTS);
            for (int i = 0; i < count; i++) {
                String artist = UserCatalog.BLOCKED_ARTISTS[random.nextInt(UserCatalog.BLOCKED_ARTISTS.length)];
                if (!blocked.contains(artist)) {
                    blocked.add(artist);
                }
            }
        }
        return blocked;
    }
    
    private List<Genre> generateFavoriteGenres() {
        List<Genre> favorites = new ArrayList<>();
        int count = MIN_FAVORITE_GENRES + random.nextInt(MAX_FAVORITE_GENRES - MIN_FAVORITE_GENRES + 1);
        Genre[] allGenres = Genre.values();
        
        for (int i = 0; i < count; i++) {
            Genre genre = allGenres[random.nextInt(allGenres.length)];
            if (!favorites.contains(genre)) {
                favorites.add(genre);
            }
        }
        return favorites;
    }
    
    private String getRandomCountry() {
        return UserCatalog.COUNTRIES[random.nextInt(UserCatalog.COUNTRIES.length)];
    }
    
    private int generateAge() {
        return MIN_AGE + random.nextInt(MAX_AGE - MIN_AGE + 1);
    }
}
