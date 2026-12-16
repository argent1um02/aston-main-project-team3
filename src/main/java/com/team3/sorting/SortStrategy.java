package com.team3.sorting;

import com.team3.collection.CustomList;
import java.util.Comparator;

public interface SortStrategy<T> {
    void sort(CustomList<T> list, Comparator<T> comparator);
}
