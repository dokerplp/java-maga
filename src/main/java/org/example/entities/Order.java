package org.example.entities;

import org.instancio.Instancio;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.Random;

import static org.instancio.Select.field;

public record Order(
        String id,
        double price,
        LocalDateTime from,
        LocalDateTime to,
        RoomType type,
        Hotel hotel,
        List<Guest> guests
) {
    private static final Random RANDOM = new Random();

    public static List<Order> generate(int n) {
        return Instancio.ofList(Order.class)
                .size(n)
                .generate(field(Order::id), gen -> gen.text().uuid())
                .generate(field(Order::price), gen -> gen.doubles().range(10000.0, 100000.0))
                .generate(field(Order::from), gen -> gen.temporal().localDateTime().range(LocalDateTime.now().minusDays(3), LocalDateTime.now()))
                .generate(field(Order::to), gen -> gen.temporal().localDateTime().range(LocalDateTime.now(), LocalDateTime.now().plusDays(3)))
                .generate(field(Order::type), gen -> gen.enumOf(RoomType.class))
                .supply(field(Order::hotel), Hotel::generate)
                .supply(field(Order::guests), () -> Guest.generate(1 + RANDOM.nextInt(4)))
                .create();
    }

    public double getPrice(long delay) {
        try {
            TimeUnit.NANOSECONDS.sleep(delay);
        } catch (InterruptedException e) {}
        return price;
    }
}
