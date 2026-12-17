package com.team3.input;

import com.team3.collection.CustomList;

public interface DataProvider<T> {

    CustomList<T> provide(int length);
}