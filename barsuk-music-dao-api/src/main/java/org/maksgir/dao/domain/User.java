package org.maksgir.dao.domain;

import org.maksgir.dao.records.UserPreferences;
import org.maksgir.dao.enums.SubscriptionType;

import java.time.LocalDate;
import java.util.Objects;

public class User {
    private String id;
    private String username;
    private LocalDate registrationDate;
    private SubscriptionType subscriptionType;
    private UserPreferences preferences;
    private String country;
    private int age;

    public User() {
    }

    public User(String id, String username, LocalDate registrationDate, 
                SubscriptionType subscriptionType, UserPreferences preferences,
                String country, int age) {
        this.id = id;
        this.username = username;
        this.registrationDate = registrationDate;
        this.subscriptionType = subscriptionType;
        this.preferences = preferences;
        this.country = country;
        this.age = age;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public SubscriptionType getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(SubscriptionType subscriptionType) {
        this.subscriptionType = subscriptionType;
    }

    public UserPreferences getPreferences() {
        return preferences;
    }

    public void setPreferences(UserPreferences preferences) {
        this.preferences = preferences;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", registrationDate=" + registrationDate +
                ", subscriptionType=" + subscriptionType +
                ", country='" + country + '\'' +
                ", age=" + age +
                '}';
    }
}
