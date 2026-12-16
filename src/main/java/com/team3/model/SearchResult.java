package com.team3.model;

import java.util.Objects;

public class SearchResult {

    private final User target;
    private final int count;

    public SearchResult(User target, int count) {
        if (target == null) {
            throw new IllegalArgumentException("Искомый пользователь не может быть null");
        }
        if (count < 0) {
            throw new IllegalArgumentException("Количество вхождений не может быть отрицательным");
        }
        this.target = target;
        this.count = count;
    }

    public User getTarget() {
        return target;
    }

    public int getCount() {
        return count;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SearchResult)) return false;
        SearchResult that = (SearchResult) o;
        return count == that.count && Objects.equals(target, that.target);
    }

    @Override
    public int hashCode() {
        return Objects.hash(target, count);
    }

    @Override
    public String toString() {
        return "SearchResult{target=" + target + ", count=" + count + '}';
    }
}
