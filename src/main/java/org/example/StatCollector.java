package org.example;

import org.example.entities.Order;
import org.example.entities.RoomType;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

public class StatCollector implements Collector<Order, Map<RoomType, Double>, Map<RoomType, Double>> {

    @Override
    public Supplier<Map<RoomType, Double>> supplier() {
        return TreeMap::new;
    }

    @Override
    public BiConsumer<Map<RoomType, Double>, Order> accumulator() {
        return (map, order) -> map.merge(order.getType(), order.getPrice(), Double::sum);
    }

    @Override
    public BinaryOperator<Map<RoomType, Double>> combiner() {
        return (m1, m2) -> {
            m1.keySet().stream().map(k1 -> m2.merge(k1, m1.get(k1), Double::sum));
            return m2;
        };
    }

    @Override
    public Function<Map<RoomType, Double>, Map<RoomType, Double>> finisher() {
        return Function.identity();
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of();
    }
}
