package org.example;

import org.example.entities.Order;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@BenchmarkMode(Mode.SingleShotTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
@Fork(1)
@State(Scope.Benchmark)
public class MyBenchmark {
    private static final long DELAY = 100000;

    @Param({"10000", "50000", "100000", "500000", "1000000"})
    int size;

    List<Order> orders;

    @Setup(Level.Trial)
    public void setup() {
        orders = Order.generate(size).stream().filter(order -> order.type() != null).toList();
    }

    @Benchmark
    public void streamDelay(Blackhole bh) {
        bh.consume(orders.stream()
                .collect(Collectors.groupingBy(Order::type, Collectors.summingDouble(order -> order.getPrice(DELAY))))
        );
    }

    @Benchmark
    public void stream(Blackhole bh) {
        bh.consume(orders.stream()
                .collect(Collectors.groupingBy(Order::type, Collectors.summingDouble(Order::price)))
        );
    }

    @Benchmark
    public void parallelStreamDelay(Blackhole bh) {
        bh.consume(orders.parallelStream()
                .collect(Collectors.groupingByConcurrent(Order::type, Collectors.summingDouble(order -> order.getPrice(DELAY))))
        );
    }

    @Benchmark
    public void parallelStream(Blackhole bh) {
        bh.consume(orders.parallelStream()
                .collect(Collectors.groupingByConcurrent(Order::type, Collectors.summingDouble(Order::price)))
        );
    }

    @Benchmark
    public void spliterator(Blackhole bh) {
        bh.consume(StreamSupport.stream(new OrderSpliterator(orders), true)
                .collect(Collectors.groupingByConcurrent(Order::type, Collectors.summingDouble(Order::price)))
        );
    }

    @Benchmark
    public void spliteratorWithDelay(Blackhole bh) {
        bh.consume(StreamSupport.stream(new OrderSpliterator(orders), true)
                .collect(Collectors.groupingByConcurrent(Order::type, Collectors.summingDouble(order -> order.getPrice(DELAY))))
        );
    }
}
