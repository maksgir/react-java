package org.maksgir.service;

import org.maksgir.dao.domain.User;
import org.maksgir.generator.user.UserGenerator;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class UserCatalogService {

    private static final int DEFAULT_CAPACITY = 100;

    private final UserGenerator userGenerator;
    private final int capacity;
    private List<User> cache;

    public UserCatalogService(UserGenerator userGenerator) {
        this(userGenerator, DEFAULT_CAPACITY);
    }

    public UserCatalogService(UserGenerator userGenerator, int capacity) {
        this.userGenerator = userGenerator;
        this.capacity = capacity;
    }

    public synchronized User getRandomUser() {
        if (cache == null) {
            cache = Collections.unmodifiableList(userGenerator.generate(capacity));
        }
        return cache.get(ThreadLocalRandom.current().nextInt(cache.size()));
    }


}


