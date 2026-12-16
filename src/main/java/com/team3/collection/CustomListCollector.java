package com.team3.collection;

import java.util.stream.Collector;

public final class CustomListCollector {

    private CustomListCollector() {
    }

    public static <T> Collector<T, CustomList<T>, CustomList<T>> toCustomList() {
        return Collector.of(
                CustomList::new,
                CustomList::add,
                (left, right) -> {
                    left.addAll(right);
                    return left;
                },
                Collector.Characteristics.IDENTITY_FINISH
        );
    }
}
