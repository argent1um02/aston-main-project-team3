package com.team3.concurrency;

import com.team3.collection.CustomList;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelOccurrenceCounter<T> {
    private final int maxWorkers;

    public ParallelOccurrenceCounter() {
        this(Runtime.getRuntime().availableProcessors());
    }

    public ParallelOccurrenceCounter(int maxWorkers) {
        if (maxWorkers < 1) {
            throw new IllegalArgumentException("Количество потоков должно быть больше нуля");
        }
        this.maxWorkers = maxWorkers;
    }

    public int countAndPrint(CustomList<T> list, T target) {
        int size = list.size();
        int count = size == 0 ? 0 : countInParallel(list, target, size);
        System.out.println("Количество вхождений: " + count);
        return count;
    }

    private int countInParallel(CustomList<T> list, T target, int size) {
        int workers = Math.min(maxWorkers, size);
        List<Callable<Integer>> tasks = new ArrayList<>(workers);
        for (int worker = 0; worker < workers; worker++) {
            int from = (int) ((long) worker * size / workers);
            int to = (int) ((long) (worker + 1) * size / workers);
            tasks.add(() -> countRange(list, target, from, to));
        }

        ExecutorService executor = Executors.newFixedThreadPool(workers);
        try {
            int count = 0;
            for (Future<Integer> result : executor.invokeAll(tasks)) {
                count += result.get();
            }
            return count;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Подсчёт вхождений прерван", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Не удалось подсчитать вхождения", e.getCause());
        } finally {
            executor.shutdownNow();
        }
    }

    private int countRange(CustomList<T> list, T target, int from, int to) {
        int count = 0;
        for (int index = from; index < to; index++) {
            if (Objects.equals(list.get(index), target)) {
                count++;
            }
        }
        return count;
    }
}
