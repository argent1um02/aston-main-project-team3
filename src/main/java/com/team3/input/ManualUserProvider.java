package com.team3.input;

import com.team3.collection.CustomList;
import com.team3.collection.CustomListCollector;
import com.team3.model.User;
import com.team3.validation.UserValidator;

import java.util.Scanner;
import java.util.stream.Stream;

public class ManualUserProvider implements DataProvider<User> {

    private final Scanner scanner;

    public ManualUserProvider(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public CustomList<User> provide(int length) {
        return Stream.generate(this::readValidUser)
                .limit(length)
                .collect(CustomListCollector.toCustomList());
    }

    private User readValidUser() {
        int id = readValidId();
        String name = readValidName();
        String password = readValidPassword();
        String email = readValidEmail();

        return User.builder()
                .id(id)
                .name(name)
                .password(password)
                .email(email)
                .build();
    }

    private int readValidId() {
        while (true) {
            System.out.print("Введите id (> 0): ");
            String input = scanner.nextLine().trim();
            try {
                int id = Integer.parseInt(input);
                if (UserValidator.isValidId(id)) {
                    return id;
                }
            } catch (NumberFormatException ignored) {
                // Повторный ввод
            }
            System.out.println("Ошибка: id должен быть целым числом больше 0.");
        }
    }

    private String readValidName() {
        while (true) {
            System.out.print("Введите имя (2-50 символов, с буквы): ");
            String name = scanner.nextLine().trim();
            if (UserValidator.isValidName(name)) {
                return name;
            }
            System.out.println("Ошибка валидации имени.");
        }
    }

    private String readValidPassword() {
        while (true) {
            System.out.print("Введите пароль (6-64 символов, без пробелов): ");
            String password = scanner.nextLine().trim();
            if (UserValidator.isValidPassword(password)) {
                return password;
            }
            System.out.println("Ошибка валидации пароля.");
        }
    }

    private String readValidEmail() {
        while (true) {
            System.out.print("Введите email (example@domain.com): ");
            String email = scanner.nextLine().trim();
            if (UserValidator.isValidEmail(email)) {
                return email;
            }
            System.out.println("Ошибка валидации email.");
        }
    }
}