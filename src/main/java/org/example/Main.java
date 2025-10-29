package org.example;

import org.example.entities.Order;
import org.example.entities.RoomType;

import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {

        Map<Long, List<Order>> ordersMap = new LinkedHashMap<>();
        ordersMap.put(5000L, Order.generate(5000));
        ordersMap.put(50000L, Order.generate(50000));
        ordersMap.put(250000L, Order.generate(250000));

        Map<String, Function<List<Order>, Map<RoomType, Double>>> functions = new LinkedHashMap<>();
        functions.put("Iteration", Main::iteration);
        functions.put("Stream", Main::stream);
        functions.put("Collector", Main::collector);

        for (var ok : ordersMap.entrySet()) {
            var count = ok.getKey();
            var orders = ok.getValue();
            for (var fk : functions.entrySet()) {
                var name = fk.getKey();
                var func = fk.getValue();

                var timeStart = Instant.now();
                func.apply(orders);
                var timeEnd = Instant.now();

                System.out.printf("Type: %s, count: %d, time: %d ms%n", name, count, timeEnd.toEpochMilli() - timeStart.toEpochMilli());
            }
            System.out.println();
        }

    }

    public static Map<RoomType, Double> iteration(List<Order> orders) {
        Map<RoomType, Double> stat = new HashMap<>();
        for (var order : orders) {
            stat.putIfAbsent(order.getType(), 0.0);
            stat.compute(order.getType(), (__, p) -> p + order.getPrice());
        }
        return stat;
    }

    public static Map<RoomType, Double> stream(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::getType, Collectors.summingDouble(Order::getPrice)));
    }

    public static Map<RoomType, Double> collector(List<Order> orders) {
        return orders.stream().collect(new StatCollector());
    }
}
