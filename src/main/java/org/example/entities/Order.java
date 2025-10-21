package org.example.entities;

import org.instancio.Instancio;

import java.time.LocalDateTime;
import java.util.List;

import static org.instancio.Select.field;

public record Order(
    String id,
    long price,
    LocalDateTime from,
    LocalDateTime to,
    RoomType type,
    Hotel hotel,
    List<Guest> guests
) {
    public static List<Order> generate(int n) {
        return Instancio.ofList(Order.class)
                .size(n)
                .generate(field(Order::id), gen -> gen.text().uuid())
                .generate(field(Order::price), gen -> gen.longs().range(100L, 2000L))
                .generate(field(Order::from), gen -> gen.temporal().localDateTime().range(LocalDateTime.now().minusDays(3), LocalDateTime.now()))
                .generate(field(Order::to), gen -> gen.temporal().localDateTime().range(LocalDateTime.now(), LocalDateTime.now().plusDays(3)))
                .generate(field(Order::type), gen -> gen.enumOf(RoomType.class))
                .supply(field(Order::hotel), Hotel::generate)
                .supply(field(Order::guests), () -> Guest.generate((int) (1 + Math.random() * 3)))
                .create();
    }
}
