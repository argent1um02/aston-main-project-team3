package com.team3.validation;

import java.util.regex.Pattern;

public final class UserValidator {

    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[\\p{L}][\\p{L}0-9_\\s-]{1,49}$");

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^\\S{6,64}$");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private UserValidator() {
    }

    public static boolean isValidId(int id) {
        return id > 0;
    }

    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidLength(int length) {
        return length > 0 && length <= 1_000_000;
    }

    public static void validateAll(int id, String name, String password, String email) {
        if (!isValidId(id)) {
            throw new ValidationException("Некорректный ID: должен быть больше 0 (получено: " + id + ")");
        }
        if (!isValidName(name)) {
            throw new ValidationException(
                    "Некорректное имя: должно начинаться с буквы и содержать от 2 до 50 символов");
        }
        if (!isValidPassword(password)) {
            throw new ValidationException(
                    "Некорректный пароль: от 6 до 64 символов без пробелов");
        }
        if (!isValidEmail(email)) {
            throw new ValidationException(
                    "Некорректный email: ожидается формат example@domain.com");
        }
    }
}
