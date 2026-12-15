package com.team3.sorting;

import com.team3.collection.CustomList;
import java.util.Comparator;

public class MergeSortStrategy<T> implements SortStrategy<T> {

    @Override
    public void sort(CustomList<T> list, Comparator<T> comparator) {
        if (list == null || comparator == null || list.size() < 2) {
            return;
        }
        mergeSort(list, 0, list.size() - 1, comparator);
    }

    private void mergeSort(CustomList<T> list, int left, int right, Comparator<T> comparator) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(list, left, mid, comparator);
        mergeSort(list, mid + 1, right, comparator);
        merge(list, left, mid, right, comparator);
    }

    private void merge(CustomList<T> list, int left, int mid, int right, Comparator<T> comparator) {
        CustomList<T> temp = new CustomList<>();
        int i = left;
        int j = mid + 1;

        while (i <= mid && j <= right) {
            if (comparator.compare(list.get(i), list.get(j)) <= 0) {
                temp.add(list.get(i++));
            } else {
                temp.add(list.get(j++));
            }
        }

        while (i <= mid) {
            temp.add(list.get(i++));
        }

        while (j <= right) {
            temp.add(list.get(j++));
        }

        for (int k = 0; k < temp.size(); k++) {
            list.set(left + k, temp.get(k));
        }
    }
}
