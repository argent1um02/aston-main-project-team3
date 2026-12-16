package com.team3.sorting;

import com.team3.collection.CustomList;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.ToIntFunction;

public class EvenOddSortStrategy<T> implements SortStrategy<T> {
    private final SortStrategy<T> baseStrategy;
    private final ToIntFunction<T> numericExtractor;

    public EvenOddSortStrategy(SortStrategy<T> baseStrategy, ToIntFunction<T> numericExtractor) {
        this.baseStrategy = Objects.requireNonNull(baseStrategy, "Базовая стратегия не может быть null");
        this.numericExtractor = Objects.requireNonNull(numericExtractor, "Экстрактор числового поля не может быть null");
    }

    @Override
    public void sort(CustomList<T> list, Comparator<T> comparator) {
        if (list == null || list.size() < 2) {
            return;
        }

        CustomList<T> evenElements = new CustomList<>();
        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            if (numericExtractor.applyAsInt(item) % 2 == 0) {
                evenElements.add(item);
            }
        }

        if (evenElements.size() < 2) {
            return;
        }

        baseStrategy.sort(evenElements, Comparator.comparingInt(numericExtractor));

        int evenIndex = 0;
        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            if (numericExtractor.applyAsInt(item) % 2 == 0) {
                list.set(i, evenElements.get(evenIndex++));
            }
        }
    }
}
