package com.team3.app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleMenuTest {

    @TempDir
    Path tempDir;

    @Test
    void fullMenuFlowLoadsSortsSearchesAndExports() throws Exception {
        Path inputFile = tempDir.resolve("input.txt");
        Path outputFile = tempDir.resolve("output.txt");

        Files.writeString(inputFile, String.join("\n",
                "5;Ольга;pass555;olga@mail.ru",
                "8;Дмитрий;pass888;dmitry@yandex.ru",
                "2;Борис;pass222;boris@mail.ru",
                "8;Дмитрий;pass888;dmitry@yandex.ru"
        ), StandardCharsets.UTF_8);

        String script = String.join("\n",
                "2",
                "4",
                "abc",
                "1", "1", "10", inputFile.toString(),
                "2", "1", "5",
                "3", "8", "Дмитрий", "pass888", "dmitry@yandex.ru",
                "4", "3",
                "1", "2", "3",
                "4",
                "0"
        );

        new ConsoleMenu(new Scanner(script), outputFile).start();

        assertTrue(Files.exists(outputFile));
        String content = Files.readString(outputFile, StandardCharsets.UTF_8);
        assertTrue(content.contains("Отсортированная коллекция (размер: 4)"));
        assertTrue(content.contains("Количество вхождений: 2"));
    }
}