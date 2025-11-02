package org.example.lab2;

import org.example.OrderSpliterator;
import org.example.entities.Order;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
@Fork(1)
@State(Scope.Benchmark)
public class BenchmarkDelay {
    private static final int DELAY_MS = 1;
    private static final int SPLITERATOR_LIMIT = 15;

    @Param({"100", "500", "1000", "5000"})
    int size;

    List<Order> orders;

    @Setup(Level.Trial)
    public void setup() {
        orders = Order.generate(size);
    }

    @org.openjdk.jmh.annotations.Benchmark
    public void streamDelay(Blackhole bh) {
        bh.consume(orders.stream()
                .collect(Collectors.groupingBy(Order::getType, Collectors.summingDouble(order -> order.getPriceDelay(DELAY_MS))))
        );
    }

    @org.openjdk.jmh.annotations.Benchmark
    public void parallelStreamDelay(Blackhole bh) {
        bh.consume(orders.parallelStream()
                .collect(Collectors.groupingByConcurrent(Order::getType, Collectors.summingDouble(order -> order.getPriceDelay(DELAY_MS))))
        );
    }

    @org.openjdk.jmh.annotations.Benchmark
    public void spliteratorDelay(Blackhole bh) {
        bh.consume(StreamSupport.stream(new OrderSpliterator(orders, SPLITERATOR_LIMIT), true)
                .collect(Collectors.groupingByConcurrent(Order::getType, Collectors.summingDouble(order -> order.getPriceDelay(DELAY_MS))))
        );
    }

}
