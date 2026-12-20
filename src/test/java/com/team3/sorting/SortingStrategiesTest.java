package com.team3.sorting;


import com.team3.collection.CustomList;
import com.team3.model.User;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class SortingStrategiesTest {

    private CustomList<User> sampleUsers() {
        CustomList<User> list = new CustomList<>();
        list.add(User.builder().id(5).name("Ольга").password("pass555").email("olga@mail.ru").build());
        list.add(User.builder().id(8).name("Дмитрий").password("pass888").email("dmitry@yandex.ru").build());
        list.add(User.builder().id(3).name("Анна").password("pass333").email("anna@gmail.com").build());
        list.add(User.builder().id(2).name("Борис").password("pass222").email("boris@mail.ru").build());
        list.add(User.builder().id(8).name("Дмитрий").password("pass888").email("dmitry@yandex.ru").build());
        list.add(User.builder().id(4).name("Вера").password("pass444").email("vera@example.com").build());
        list.add(User.builder().id(7).name("Елена").password("pass777").email("elena@mail.ru").build());
        list.add(User.builder().id(6).name("Глеб").password("pass666").email("gleb@mail.ru").build());
        return list;
    }

    @Test
    void quickSortAndMergeSortSortByAllFourFields() {
        assertSortedAllFields(new QuickSortStrategy<>());
        assertSortedAllFields(new MergeSortStrategy<>());
    }

    @Test
    void evenOddSortSortsEvenIdsAndKeepsOddIdsInPlace() {
        int[] expectedIds = {5, 2, 3, 4, 6, 8, 7, 8};

        for (SortStrategy<User> base : List.of(new QuickSortStrategy<User>(), new MergeSortStrategy<User>())) {
            CustomList<User> list = sampleUsers();
            SorterContext<User> context = new SorterContext<>();
            context.setStrategy(new EvenOddSortStrategy<>(base, User::getId));
            context.sort(list, UserComparators.BY_ID);

            assertEquals(expectedIds.length, list.size());
            for (int i = 0; i < expectedIds.length; i++) {
                assertEquals(expectedIds[i], list.get(i).getId());
            }
        }
    }

    @Test
    void sorterContextThrowsWithoutStrategyAndHandlesEdgeSizes() {
        SorterContext<User> context = new SorterContext<>();
        assertThrows(IllegalStateException.class, () -> context.sort(sampleUsers(), UserComparators.BY_ID));

        CustomList<User> empty = new CustomList<>();
        CustomList<User> single = new CustomList<>();
        single.add(User.builder().id(1).name("Иван").password("pass123").email("a@b.ru").build());

        context.setStrategy(new QuickSortStrategy<>());
        assertDoesNotThrow(() -> context.sort(empty, UserComparators.BY_ID));
        assertDoesNotThrow(() -> context.sort(single, UserComparators.BY_ID));

        context.setStrategy(new MergeSortStrategy<>());
        assertDoesNotThrow(() -> context.sort(empty, UserComparators.BY_ID));
        assertDoesNotThrow(() -> context.sort(single, UserComparators.BY_ID));
    }

    private void assertSortedAllFields(SortStrategy<User> strategy) {
        assertSorted(strategy, UserComparators.BY_ID);
        assertSorted(strategy, UserComparators.BY_NAME);
        assertSorted(strategy, UserComparators.BY_PASSWORD);
        assertSorted(strategy, UserComparators.BY_EMAIL);
    }

    private void assertSorted(SortStrategy<User> strategy, Comparator<User> comparator) {
        CustomList<User> list = sampleUsers();
        strategy.sort(list, comparator);
        for (int i = 1; i < list.size(); i++) {
            assertTrue(comparator.compare(list.get(i - 1), list.get(i)) <= 0);
        }
    }
}
