package com.team3.sorting;

import com.team3.collection.CustomList;
import java.util.Comparator;

public class SorterContext<T> {
    private SortStrategy<T> strategy;

    public void setStrategy(SortStrategy<T> strategy) {
        this.strategy = strategy;
    }

    public void sort(CustomList<T> list, Comparator<T> comparator) {
        if (strategy == null) {
            throw new IllegalStateException("Стратегия сортировки не выбрана");
        }
        strategy.sort(list, comparator);
    }
}
