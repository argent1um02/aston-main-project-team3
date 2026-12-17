package com.team3.input;

import com.team3.collection.CustomList;
import com.team3.collection.CustomListCollector;
import com.team3.model.User;
import com.team3.validation.ValidationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;

public class FileUserProvider implements DataProvider<User> {

    private final Path filePath;

    public FileUserProvider(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "Путь к файлу не может быть null");
    }

    @Override
    public CustomList<User> provide(int length) {
        if (!Files.exists(filePath)) {
            System.out.println("Файл не найден: " + filePath.toAbsolutePath());
            return new CustomList<>();
        }

        try (Stream<String> lines = Files.lines(filePath)) {
            return lines
                    .map(this::parseLineSafely)
                    .filter(Objects::nonNull)
                    .limit(length)
                    .collect(CustomListCollector.toCustomList());
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
            return new CustomList<>();
        }
    }

    private User parseLineSafely(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        String[] parts = line.split(";");
        if (parts.length != 4) {
            System.out.println("Предупреждение: пропущена строка (нужно 4 поля через ';'): " + line);
            return null;
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String password = parts[2].trim();
            String email = parts[3].trim();

            return User.builder()
                    .id(id)
                    .name(name)
                    .password(password)
                    .email(email)
                    .build();
        } catch (NumberFormatException | ValidationException e) {
            System.out.println("Предупреждение: невалидная строка (" + e.getMessage() + "): " + line);
            return null;
        }
    }
}