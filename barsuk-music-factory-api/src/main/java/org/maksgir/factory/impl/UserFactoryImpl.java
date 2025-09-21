package org.maksgir.factory.impl;

import org.maksgir.dao.domain.User;
import org.maksgir.factory.UserFactory;
import org.maksgir.factory.dto.UserRequest;

public class UserFactoryImpl implements UserFactory {
    
    @Override
    public User create(UserRequest request) {
        User user = new User();
        user.setId(request.id());
        user.setUsername(request.username());
        user.setRegistrationDate(request.registrationDate());
        user.setSubscriptionType(request.subscriptionType());
        user.setPreferences(request.preferences());
        user.setCountry(request.country());
        user.setAge(request.age());
        return user;
    }
}
