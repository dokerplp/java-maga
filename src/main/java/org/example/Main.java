package org.example;

import com.google.gson.Gson;
import org.example.entities.Order;
import org.example.entities.RoomType;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {

        Gson gson = new Gson();

        Map<Long, List<Order>> ordersMap = Map.of(5000L, Order.generate(5000), 50000L, Order.generate(50000), 250000L, Order.generate(250000));
        Map<String, Function<List<Order>, Map<RoomType, Long>>> functions = Map.of("Iteration", Main::var1, "Stream API", Main::var2, "Collector", Main::var3);

        for (var ok : ordersMap.entrySet()) {
            var count = ok.getKey();
            var orders = ok.getValue();
            for (var fk : functions.entrySet()) {
                var name = fk.getKey();
                var func = fk.getValue();

                var timeStart = Instant.now();
                var stat = func.apply(orders);
                var timeEnd = Instant.now();

                System.out.printf("Type: %s, count: %d, time: %d ns, %d ms\nStat: %s\n", name, count, timeEnd.getNano() - timeStart.getNano(), timeEnd.toEpochMilli() - timeStart.toEpochMilli(), gson.toJson(stat));
            }
        }

    }

    public static Map<RoomType, Long> var1(List<Order> orders) {
        Map<RoomType, Long> stat = new HashMap<>();
        for (var order: orders) {
            stat.putIfAbsent(order.type(), 0L);
            stat.compute(order.type(), (__, p) -> p + order.price());
        }
        return stat;
    }

    public static Map<RoomType, Long> var2(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::type, Collectors.summingLong(Order::price)));
    }

    public static Map<RoomType, Long> var3(List<Order> orders) {
        return orders.stream().collect(new StatCollector());
    }
}

