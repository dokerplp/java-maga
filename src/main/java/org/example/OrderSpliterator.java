package org.example;

import org.example.entities.Order;

import java.util.*;
import java.util.function.Consumer;

public class OrderSpliterator implements Spliterator<Order> {
    private final List<Order> orders;
    private int index;
    private static final long LIMIT = 15000;

    public OrderSpliterator(List<Order> orders) {
        this.orders = orders;
        this.index = 0;
    }

    @Override
    public boolean tryAdvance(Consumer<? super Order> action) {
        if (index < orders.size()) {
            action.accept(orders.get(index++));
            return true;
        }
        return false;
    }

    @Override
    public Spliterator<Order> trySplit() {
        int remaining = orders.size() - index;
        if (remaining <= LIMIT) return null;

        int mid = index + remaining / 2;
        List<Order> subList = orders.subList(index, mid);
        index = mid;
        return new OrderSpliterator(subList);
    }

    @Override
    public long estimateSize() {
        return (long) orders.size() - index;
    }

    @Override
    public int characteristics() {
        return ORDERED | SIZED | SUBSIZED | IMMUTABLE | NONNULL;
    }
}
