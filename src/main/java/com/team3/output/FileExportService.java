package com.team3.output;

import com.team3.collection.CustomList;
import com.team3.model.SearchResult;
import com.team3.model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class FileExportService {

    public void appendCollection(Path path, CustomList<User> list) {
        if (path == null || list == null) {
            return;
        }

        List<String> lines = new ArrayList<>();
        lines.add("=== Отсортированная коллекция (размер: " + list.size() + ") ===");
        for (User user : list) {
            lines.add(user.toString());
        }
        lines.add("");

        appendLines(path, lines);
    }

    public void appendSearchResult(Path path, SearchResult result) {
        if (path == null || result == null) {
            return;
        }

        List<String> lines = new ArrayList<>();
        lines.add("=== Результат поиска ===");
        lines.add("Искомый пользователь: " + result.getTarget());
        lines.add("Количество вхождений: " + result.getCount());
        lines.add("");

        appendLines(path, lines);
    }

    private void appendLines(Path path, List<String> lines) {
        try {
            Files.write(
                    path,
                    lines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            System.out.println("Данные успешно записаны в файл: " + path.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Ошибка записи в файл: " + e.getMessage());
        }
    }
}