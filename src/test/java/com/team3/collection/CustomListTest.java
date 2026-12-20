package com.team3.collection;

import com.team3.model.User;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CustomListTest {

    @Test
    void addGetSetResizeAndClearWorkCorrectly() {
        CustomList<String> list = new CustomList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.stream().count());

        for (int i = 0; i < 25; i++) {
            list.add("Item-" + i);
        }
        assertEquals(25, list.size());
        assertFalse(list.isEmpty());
        assertEquals("Item-0", list.get(0));
        assertEquals("Item-24", list.get(24));

        String old = list.set(0, "Updated");
        assertEquals("Item-0", old);
        assertEquals("Updated", list.get(0));
        assertEquals(25, list.stream().count());

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    void addAllExpandsCapacityAndIgnoresNullOrEmpty() {
        CustomList<Integer> base = new CustomList<>();
        CustomList<Integer> batch = new CustomList<>();
        for (int i = 1; i <= 100; i++) {
            batch.add(i);
        }

        base.addAll(null);
        base.addAll(new CustomList<>());
        assertEquals(0, base.size());

        base.addAll(batch);
        assertEquals(100, base.size());
        assertEquals(1, base.get(0));
        assertEquals(100, base.get(99));
    }

    @Test
    void iteratorAndBoundaryChecksWorkCorrectly() {
        CustomList<String> list = new CustomList<>();
        list.add("A");
        list.add("B");

        int count = 0;
        for (String s : list) {
            assertNotNull(s);
            count++;
        }
        assertEquals(2, count);

        Iterator<String> it = list.iterator();
        assertEquals("A", it.next());
        assertEquals("B", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);

        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(2));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(2, "C"));
        assertThrows(IllegalArgumentException.class, () -> new CustomList<>(-1));
    }

    @Test
    void collectorWorksForSequentialAndParallelStreams() {
        CustomList<String> seq = Stream.of("one", "two", "three")
                .collect(CustomListCollector.toCustomList());
        assertEquals(3, seq.size());
        assertEquals("two", seq.get(1));

        CustomList<User> parallel = IntStream.rangeClosed(1, 200)
                .parallel()
                .mapToObj(i -> User.builder()
                        .id(i)
                        .name("User_" + i)
                        .password("pass1234")
                        .email("u" + i + "@mail.ru")
                        .build())
                .collect(CustomListCollector.toCustomList());

        assertEquals(200, parallel.size());
        for (int i = 0; i < 200; i++) {
            assertEquals(i + 1, parallel.get(i).getId());
        }
    }
}
