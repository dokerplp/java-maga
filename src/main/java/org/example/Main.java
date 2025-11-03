package org.example;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.example.entities.Order;
import org.example.entities.RoomType;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {
    private static final int DELAY_MS = 1;
    private static final int BATCH_SIZE = 100000;

    public static void main(String[] args) {

        Map<Long, List<Order>> ordersMap = new LinkedHashMap<>();
//        ordersMap.put(5000L, Order.generate(5000));
//        ordersMap.put(50000L, Order.generate(50000));
//        ordersMap.put(250000L, Order.generate(250000));

        ordersMap.put(500L, Order.generate(500));
        ordersMap.put(2000L, Order.generate(2000));

//        ordersMap.put(100000L, Order.generate(100000));

        Map<String, Function<List<Order>, Map<RoomType, Double>>> functions = new LinkedHashMap<>();
//        functions.put("Iteration", Main::iteration);
//        functions.put("Stream", Main::stream);
//        functions.put("Collector", Main::collector);

        functions.put("parallelStreamDelay", Main::parallelStreamDelay);
        functions.put("observableDelay", Main::observableDelay);

//        functions.put("parallelStream", Main::parallelStream);
//        functions.put("flowable", Main::flowable);

        for (var ok : ordersMap.entrySet()) {
            var count = ok.getKey();
            var orders = ok.getValue();
            for (var fk : functions.entrySet()) {
                var name = fk.getKey();
                var func = fk.getValue();

                var timeStart = Instant.now();
                var result = func.apply(orders);
                var timeEnd = Instant.now();

                System.out.printf("Type: %s, count: %d, time: %d ms%n", name, count, timeEnd.toEpochMilli() - timeStart.toEpochMilli());
                for (var entry : result.entrySet()) {
                    System.out.print(entry.getKey() + "=" + entry.getValue() + ";");
                }
                System.out.println();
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

    public static Map<RoomType, Double> parallelStreamDelay(List<Order> orders) {
        return orders.parallelStream()
                .collect(Collectors.groupingByConcurrent(Order::getType,
                        Collectors.summingDouble(order -> order.getPriceDelay(DELAY_MS))));
    }

    public static Map<RoomType, Double> observableDelay(List<Order> orders) {
        return Observable.fromIterable(orders)
                .flatMap(order -> Observable.fromCallable(() -> Map.entry(order.getType(), order.getPriceDelay(DELAY_MS)))
                        .subscribeOn(Schedulers.io()))
                .collect(
                        HashMap<RoomType, Double>::new,
                        (map, entry) -> map.merge(entry.getKey(), entry.getValue(), Double::sum)
                )
                .blockingGet();
    }

    public static Map<RoomType, Double> parallelStream(List<Order> orders) {
        return orders.parallelStream()
                .collect(Collectors.groupingByConcurrent(Order::getType,
                        Collectors.summingDouble(Order::getPrice)));
    }

    public static Map<RoomType, Double> flowable(List<Order> orders) {
        ConcurrentMap<RoomType, Double> result = new ConcurrentHashMap<>();
        OrderSubscriber subscriber = new OrderSubscriber(BATCH_SIZE, result);

        Flowable.fromIterable(orders)
                .observeOn(Schedulers.computation())
                .blockingSubscribe(subscriber);

        return result;
    }

}
