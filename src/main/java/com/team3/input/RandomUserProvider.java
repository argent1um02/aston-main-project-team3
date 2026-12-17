package com.team3.input;

import com.team3.collection.CustomList;
import com.team3.collection.CustomListCollector;
import com.team3.model.User;

import java.util.Random;
import java.util.stream.Stream;

public class RandomUserProvider implements DataProvider<User> {

    private static final int MIN_ID = 1;
    private static final int MAX_ID = 20;

    private static final String[] NAMES = {
            "Иван", "Мария", "Алексей", "Ольга", "Дмитрий", "Анна", "Сергей", "Елена"
    };
    private static final String[] EMAIL_PREFIXES = {
            "ivan", "maria", "alex", "olga", "dmitry", "anna", "sergey", "elena"
    };
    private static final String[] PASSWORDS = {
            "pass123", "qwerty", "admin123", "secret12", "user2024", "password"
    };
    private static final String[] DOMAINS = {
            "mail.ru", "yandex.ru", "gmail.com", "example.com"
    };

    private final Random random = new Random();

    @Override
    public CustomList<User> provide(int length) {
        return Stream.generate(this::generateUser)
                .limit(length)
                .collect(CustomListCollector.toCustomList());
    }

    private User generateUser() {
        int id = MIN_ID + random.nextInt(MAX_ID - MIN_ID + 1);
        int nameIndex = random.nextInt(NAMES.length);

        String name = NAMES[nameIndex];
        String prefix = EMAIL_PREFIXES[nameIndex];
        String password = PASSWORDS[random.nextInt(PASSWORDS.length)];
        String domain = DOMAINS[random.nextInt(DOMAINS.length)];
        String email = prefix + id + "@" + domain;

        return User.builder()
                .id(id)
                .name(name)
                .password(password)
                .email(email)
                .build();
    }
}