package com.team3.app;

import com.team3.collection.CustomList;
import com.team3.concurrency.ParallelOccurrenceCounter;
import com.team3.input.DataProvider;
import com.team3.input.FileUserProvider;
import com.team3.input.ManualUserProvider;
import com.team3.input.RandomUserProvider;
import com.team3.model.SearchResult;
import com.team3.model.User;
import com.team3.output.FileExportService;
import com.team3.sorting.EvenOddSortStrategy;
import com.team3.sorting.MergeSortStrategy;
import com.team3.sorting.QuickSortStrategy;
import com.team3.sorting.SortStrategy;
import com.team3.sorting.SorterContext;
import com.team3.sorting.UserComparators;
import com.team3.validation.UserValidator;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.IntPredicate;

public class ConsoleMenu {
    private final Scanner scanner;
    private final Path outputPath;
    private final DataProvider<User> manualProvider;
    private final DataProvider<User> randomProvider;
    private final Function<Path, DataProvider<User>> fileProvider;
    private final SorterContext<User> sorter;
    private final ParallelOccurrenceCounter<User> counter = new ParallelOccurrenceCounter<>();
    private final FileExportService exportService;

    private CustomList<User> users = new CustomList<>();
    private boolean isSorted;
    private SearchResult lastSearchResult;

    public ConsoleMenu(Scanner scanner, Path outputPath) {
        this(scanner, outputPath, new ManualUserProvider(scanner), new RandomUserProvider(),
                FileUserProvider::new, new SorterContext<>(), new FileExportService());
    }

    ConsoleMenu(Scanner scanner, Path outputPath, DataProvider<User> manualProvider,
                DataProvider<User> randomProvider, Function<Path, DataProvider<User>> fileProvider,
                SorterContext<User> sorter, FileExportService exportService) {
        this.scanner = scanner;
        this.outputPath = outputPath;
        this.manualProvider = manualProvider;
        this.randomProvider = randomProvider;
        this.fileProvider = fileProvider;
        this.sorter = sorter;
        this.exportService = exportService;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("""
                    1. Заполнить коллекцию
                    2. Отсортировать коллекцию
                    3. Подсчитать вхождения пользователя
                    4. Сохранить в файл
                    0. Выход""");
            try {
                int command = readChoice("Выберите команду: ", 0, 4);
                switch (command) {
                    case 1 -> loadUsers();
                    case 2 -> sortUsers();
                    case 3 -> searchUser();
                    case 4 -> exportResults();
                    case 0 -> running = false;
                }
            } catch (NoSuchElementException e) {
                if (scanner.hasNextLine()) {
                    throw e;
                }
                return;
            }
        }
    }

    private void loadUsers() {
        int source = readChoice("Источник данных: 1 — файл, 2 — случайные, 3 — вручную: ", 1, 3);
        int length = readNumber("Размер коллекции (1–1000000): ", UserValidator::isValidLength);
        try {
            DataProvider<User> provider = switch (source) {
                case 1 -> fileProvider.apply(readInputPath());
                case 2 -> randomProvider;
                case 3 -> manualProvider;
                default -> throw new IllegalStateException("Неизвестный источник данных");
            };
            users = provider.provide(length);
            isSorted = false;
            lastSearchResult = null;
            System.out.println("Загружено пользователей: " + users.size());
        } catch (IllegalArgumentException | UncheckedIOException e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
        }
    }

    private Path readInputPath() {
        System.out.print("Путь к файлу (id;name;password;email): ");
        String value = scanner.nextLine().trim();
        try {
            Path path = Path.of(value);
            if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
                throw new IllegalArgumentException("Файл недоступен для чтения");
            }
            return path;
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("Некорректный путь к файлу", e);
        }
    }

    private void sortUsers() {
        if (!hasUsers()) {
            return;
        }
        int algorithm = readChoice("Алгоритм: 1 — быстрая, 2 — слиянием: ", 1, 2);
        SortStrategy<User> strategy = algorithm == 1 ? new QuickSortStrategy<>() : new MergeSortStrategy<>();
        int field = readChoice("Поле: 1 — id, 2 — имя, 3 — пароль, 4 — email, 5 — только чётные id: ", 1, 5);
        Comparator<User> comparator = switch (field) {
            case 2 -> UserComparators.BY_NAME;
            case 3 -> UserComparators.BY_PASSWORD;
            case 4 -> UserComparators.BY_EMAIL;
            default -> UserComparators.BY_ID;
        };
        if (field == 5) {
            strategy = new EvenOddSortStrategy<>(strategy, User::getId);
        }
        sorter.setStrategy(strategy);
        sorter.sort(users, comparator);
        isSorted = true;
        System.out.println("Отсортированная коллекция:");
        for (User user : users) {
            System.out.println(user);
        }
    }

    private void searchUser() {
        if (!hasUsers()) {
            return;
        }
        System.out.println("Введите данные искомого пользователя:");
        User target = manualProvider.provide(1).get(0);
        try {
            int count = counter.countAndPrint(users, target);
            lastSearchResult = new SearchResult(target, count);
        } catch (IllegalStateException e) {
            System.out.println("Ошибка поиска: " + e.getMessage());
        }
    }

    private void exportResults() {
        if (!isSorted && lastSearchResult == null) {
            System.out.println("Сначала отсортируйте коллекцию или выполните поиск.");
            return;
        }
        boolean saveCollection = isSorted;
        boolean saveSearch = lastSearchResult != null;
        if (saveCollection && saveSearch) {
            int choice = readChoice("Сохранить: 1 — коллекцию, 2 — результат поиска, 3 — оба: ", 1, 3);
            saveCollection = choice != 2;
            saveSearch = choice != 1;
        }
        if (saveCollection) {
            exportService.appendCollection(outputPath, users);
        }
        if (saveSearch) {
            exportService.appendSearchResult(outputPath, lastSearchResult);
        }
    }

    private boolean hasUsers() {
        if (users.isEmpty()) {
            System.out.println("Коллекция пуста. Сначала добавьте пользователей.");
            return false;
        }
        return true;
    }

    private int readChoice(String prompt, int min, int max) {
        return readNumber(prompt, value -> value >= min && value <= max);
    }

    private int readNumber(String prompt, IntPredicate isValid) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (isValid.test(value)) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Некорректное число. Повторите ввод.");
        }
    }
}
