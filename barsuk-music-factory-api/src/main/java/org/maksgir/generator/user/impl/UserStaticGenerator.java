package org.maksgir.generator.user.impl;

import org.maksgir.catalog.UserCatalog;
import org.maksgir.generator.user.abs.AUserGenerator;
import org.maksgir.factory.UserFactory;


public class UserStaticGenerator extends AUserGenerator {


    public UserStaticGenerator(UserFactory userFactory) {
        super(userFactory);
    }

    @Override
    protected String generateUsername() {
        return UserCatalog.USERNAMES[random.nextInt(UserCatalog.USERNAMES.length)] + random.nextInt(100);
    }

    @Override
    protected String generateCountry() {
        return UserCatalog.COUNTRIES[random.nextInt(UserCatalog.COUNTRIES.length)];
    }

    @Override
    protected String randomBlockedArtist() {
        return UserCatalog.BLOCKED_ARTISTS[random.nextInt(UserCatalog.BLOCKED_ARTISTS.length)];
    }
}
