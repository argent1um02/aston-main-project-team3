package com.team3.concurrency;

import com.team3.collection.CustomList;
import com.team3.collection.CustomListCollector;
import com.team3.model.User;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ParallelOccurrenceCounterTest {

    @Test
    void countsZeroOneAndManyOccurrencesCorrectly() {
        User target = User.builder().id(8).name("Дмитрий").password("pass888").email("d@yandex.ru").build();
        User other = User.builder().id(1).name("Иван").password("pass111").email("i@mail.ru").build();

        ParallelOccurrenceCounter<User> counter = new ParallelOccurrenceCounter<>(4);

        assertEquals(0, counter.countAndPrint(new CustomList<>(), target));

        CustomList<User> tiny = new CustomList<>();
        tiny.add(target);
        tiny.add(other);
        assertEquals(1, new ParallelOccurrenceCounter<User>(8).countAndPrint(tiny, target));

        CustomList<User> big = IntStream.rangeClosed(1, 10_000)
                .mapToObj(i -> (i % 100 == 0) ? target : other)
                .collect(CustomListCollector.toCustomList());
        assertEquals(100, counter.countAndPrint(big, target));
        assertEquals(0, counter.countAndPrint(big,
                User.builder().id(99).name("Никто").password("pass999").email("no@mail.ru").build()));
    }

    @Test
    void rejectsNonPositiveWorkers() {
        assertThrows(IllegalArgumentException.class, () -> new ParallelOccurrenceCounter<>(0));
        assertThrows(IllegalArgumentException.class, () -> new ParallelOccurrenceCounter<>(-2));
    }
}
