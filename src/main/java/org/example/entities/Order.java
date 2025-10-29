package org.example.entities;

import org.instancio.Instancio;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.Random;

import static org.instancio.Select.field;

public class Order {
    private final String id;
    private final double price;
    private final LocalDateTime from;
    private final LocalDateTime to;
    private final RoomType type;
    private final Hotel hotel;
    private final List<Guest> guests;

    public Order(String id, double price, LocalDateTime from, LocalDateTime to, RoomType type, Hotel hotel, List<Guest> guests) {
        this.id = id;
        this.price = price;
        this.from = from;
        this.to = to;
        this.type = type;
        this.hotel = hotel;
        this.guests = guests;
    }

    private static final Random RANDOM = new Random();

    public static List<Order> generate(int n) {
        return Instancio.ofList(Order.class)
                .size(n)
                .generate(field(Order::getId), gen -> gen.text().uuid())
                .generate(field(Order::getPrice), gen -> gen.doubles().range(10000.0, 100000.0))
                .generate(field(Order::getFrom), gen -> gen.temporal().localDateTime().range(LocalDateTime.now().minusDays(3), LocalDateTime.now()))
                .generate(field(Order::getTo), gen -> gen.temporal().localDateTime().range(LocalDateTime.now(), LocalDateTime.now().plusDays(3)))
                .generate(field(Order::getType), gen -> gen.enumOf(RoomType.class))
                .supply(field(Order::getGuests), Hotel::generate)
                .supply(field(Order::getGuests), () -> Guest.generate(1 + RANDOM.nextInt(4)))
                .create();
    }

    public double getPriceDelay(long delay) {
        try {
            TimeUnit.MILLISECONDS.sleep(delay);
        } catch (InterruptedException e) {}
        return price;
    }

    public List<Guest> getGuests() {
        return guests;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public RoomType getType() {
        return type;
    }

    public LocalDateTime getTo() {
        return to;
    }

    public LocalDateTime getFrom() {
        return from;
    }

    public double getPrice() {
        return price;
    }

    public String getId() {
        return id;
    }
}
