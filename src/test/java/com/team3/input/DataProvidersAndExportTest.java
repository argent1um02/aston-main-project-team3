package com.team3.input;

import com.team3.collection.CustomList;
import com.team3.model.SearchResult;
import com.team3.model.User;
import com.team3.output.FileExportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class DataProvidersAndExportTest {

    @TempDir
    Path tempDir;

    @Test
    void fileUserProviderSkipsInvalidLinesRespectsLimitAndHandlesMissingFile() throws Exception {
        Path file = tempDir.resolve("users.txt");
        String content = String.join("\n",
                "5;Ольга;pass555;olga@mail.ru",
                "4;  Вера  ;pass444;  vera@example.com  ",
                "",
                "1;МалоПолей",
                "abc;Иван;pass123;ivan@mail.ru",
                "-5;Иван;pass123;ivan@mail.ru",
                "10;Иван;123;ivan@mail.ru",
                "12;Иван;pass123;bad_email",
                "6;Глеб;pass666;gleb@mail.ru"
        );
        Files.writeString(file, content, StandardCharsets.UTF_8);

        FileUserProvider provider = new FileUserProvider(file);
        CustomList<User> all = provider.provide(10);
        assertEquals(3, all.size());
        assertEquals("Вера", all.get(1).getName());
        assertEquals("vera@example.com", all.get(1).getEmail());

        CustomList<User> limited = provider.provide(2);
        assertEquals(2, limited.size());

        CustomList<User> missing = new FileUserProvider(tempDir.resolve("missing.txt")).provide(5);
        assertTrue(missing.isEmpty());
    }

    @Test
    void randomUserProviderGeneratesValidUsersOfRequestedLength() {
        CustomList<User> users = new RandomUserProvider().provide(20);
        assertEquals(20, users.size());
        for (User user : users) {
            assertNotNull(user);
            assertTrue(user.getId() > 0);
        }
    }

    @Test
    void manualUserProviderRetriesOnInvalidInput() {
        String input = String.join("\n",
                "abc", "-1", "42",
                "1Bad", "Иван",
                "123", "secret12",
                "bad_mail", "ivan@mail.ru"
        );
        CustomList<User> users = new ManualUserProvider(new Scanner(input)).provide(1);
        assertEquals(1, users.size());
        assertEquals(42, users.get(0).getId());
        assertEquals("Иван", users.get(0).getName());
        assertEquals("secret12", users.get(0).getPassword());
        assertEquals("ivan@mail.ru", users.get(0).getEmail());
    }

    @Test
    void fileExportServiceAppendsWithoutOverwriting() throws Exception {
        Path out = tempDir.resolve("output.txt");
        User user = User.builder().id(8).name("Дмитрий").password("pass888").email("d@yandex.ru").build();
        CustomList<User> list = new CustomList<>();
        list.add(user);

        FileExportService service = new FileExportService();
        service.appendCollection(out, list);
        service.appendSearchResult(out, new SearchResult(user, 2));

        String result = Files.readString(out, StandardCharsets.UTF_8);
        assertTrue(result.contains("Отсортированная коллекция (размер: 1)"));
        assertTrue(result.contains(user.toString()));
        assertTrue(result.contains("Результат поиска"));
        assertTrue(result.contains("Количество вхождений: 2"));
    }
}
