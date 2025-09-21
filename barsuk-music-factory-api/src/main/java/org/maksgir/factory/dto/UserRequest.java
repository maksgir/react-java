package org.maksgir.factory.dto;

import org.maksgir.dao.enums.SubscriptionType;
import org.maksgir.dao.records.UserPreferences;

import java.time.LocalDate;

public record UserRequest(
    String id,
    String username,
    LocalDate registrationDate,
    SubscriptionType subscriptionType,
    UserPreferences preferences,
    String country,
    int age
) {
}
