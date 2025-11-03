package org.example.lab3;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.example.OrderSubscriber;
import org.example.entities.Order;
import org.example.entities.RoomType;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
@Fork(1)
@State(Scope.Benchmark)
public class Benchmark {
    private static final int BATCH_SIZE = 100;

    @Param({"100000"})
    int size;

    List<Order> orders;

    @Setup(Level.Trial)
    public void setup() {
        orders = Order.generate(size);
    }

    @org.openjdk.jmh.annotations.Benchmark
    public void parallelStream(Blackhole bh) {
        bh.consume(orders.parallelStream()
                .collect(Collectors.groupingByConcurrent(Order::getType, Collectors.summingDouble(Order::getPrice)))
        );
    }

    @org.openjdk.jmh.annotations.Benchmark
    public void flowable(Blackhole bh) {
        ConcurrentMap<RoomType, Double> result = new ConcurrentHashMap<>();
        OrderSubscriber subscriber = new OrderSubscriber(BATCH_SIZE, result);

        Flowable.fromIterable(orders)
                .subscribeOn(Schedulers.computation())
                .blockingSubscribe(subscriber);

        bh.consume(result);
    }

}
