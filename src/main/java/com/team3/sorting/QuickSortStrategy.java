package com.team3.sorting;

import com.team3.collection.CustomList;
import java.util.Comparator;

public class QuickSortStrategy<T> implements SortStrategy<T> {

    @Override
    public void sort(CustomList<T> list, Comparator<T> comparator) {
        if (list == null || comparator == null || list.size() < 2) {
            return;
        }
        quickSort(list, 0, list.size() - 1, comparator);
    }

    private void quickSort(CustomList<T> list, int low, int high, Comparator<T> comparator) {
        if (low >= high) {
            return;
        }

        int middle = low + (high - low) / 2;
        T pivot = list.get(middle);

        int i = low;
        int j = high;

        while (i <= j) {
            while (comparator.compare(list.get(i), pivot) < 0) {
                i++;
            }
            while (comparator.compare(list.get(j), pivot) > 0) {
                j--;
            }
            if (i <= j) {
                swap(list, i, j);
                i++;
                j--;
            }
        }

        if (low < j) {
            quickSort(list, low, j, comparator);
        }
        if (i < high) {
            quickSort(list, i, high, comparator);
        }
    }

    private void swap(CustomList<T> list, int i, int j) {
        T temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}
