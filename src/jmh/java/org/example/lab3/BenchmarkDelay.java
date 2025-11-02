package org.example.lab3;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.example.entities.Order;
import org.example.entities.RoomType;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
@Fork(1)
@State(Scope.Benchmark)
public class BenchmarkDelay {
    private static final int DELAY_MS = 1;

    @Param({"500", "2000"})
    int size;

    List<Order> orders;

    @Setup(Level.Trial)
    public void setup() {
        orders = Order.generate(size);
    }

    @org.openjdk.jmh.annotations.Benchmark
    public void parallelStreamDelay(Blackhole bh) {
        bh.consume(orders.parallelStream()
                .collect(Collectors.groupingByConcurrent(Order::getType, Collectors.summingDouble(order -> order.getPriceDelay(DELAY_MS))))
        );
    }

    @org.openjdk.jmh.annotations.Benchmark
    public void observableDelay(Blackhole bh) {
        bh.consume(Observable.fromIterable(orders)
                .flatMap(order -> Observable.fromCallable(() -> Map.entry(order.getType(), order.getPriceDelay(DELAY_MS)))
                        .subscribeOn(Schedulers.io()))
                .collect(
                        HashMap<RoomType, Double>::new,
                        (map, entry) -> map.merge(entry.getKey(), entry.getValue(), Double::sum)
                )
                .blockingGet()
        );
    }

}
