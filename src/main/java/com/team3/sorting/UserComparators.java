package com.team3.sorting;

import com.team3.model.User;
import java.util.Comparator;

public final class UserComparators {
    private UserComparators() {
    }

    public static final Comparator<User> BY_ID = Comparator.comparingInt(User::getId);
    public static final Comparator<User> BY_NAME = Comparator.comparing(User::getName);
    public static final Comparator<User> BY_PASSWORD = Comparator.comparing(User::getPassword);
    public static final Comparator<User> BY_EMAIL = Comparator.comparing(User::getEmail);
}
