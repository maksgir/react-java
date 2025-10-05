package org.maksgir.generator.user.impl;

import com.github.javafaker.Faker;
import org.maksgir.factory.UserFactory;
import org.maksgir.generator.user.abs.AUserGenerator;


public class UserFakerGenerator extends AUserGenerator {
    protected final Faker faker = new Faker();
    public UserFakerGenerator(UserFactory userFactory) {
        super(userFactory);
    }

    @Override
    protected String generateUsername() {
        String[] patterns = new String[] {
                faker.name().username(),
                faker.music().genre().toLowerCase() + faker.number().numberBetween(1, 999),
                faker.music().instrument().toLowerCase() + "lover",
                faker.name().firstName().toLowerCase() + "music"
        };
        return patterns[random.nextInt(patterns.length)];
    }

    @Override
    protected String generateCountry() {
        return faker.address().country();
    }

    @Override
    protected String randomBlockedArtist() {
        return faker.artist().name();
    }
}


