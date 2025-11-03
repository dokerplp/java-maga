package org.example;

import org.example.entities.Order;
import org.example.entities.RoomType;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

import java.util.concurrent.ConcurrentMap;

public class OrderSubscriber implements Subscriber<Order> {
    private Subscription subscription;
    private final int batchSize;
    private int processed;
    private final ConcurrentMap<RoomType, Double> result;

    public OrderSubscriber(int batchSize, ConcurrentMap<RoomType, Double> result) {
        this.batchSize = batchSize;
        this.result = result;
        this.processed = 0;
    }

    @Override
    public void onSubscribe(Subscription s) {
        this.subscription = s;
        subscription.request(batchSize);
    }

    @Override
    public void onNext(Order order) {
        result.merge(order.getType(), order.getPrice(), Double::sum);
        processed++;
        if (processed % batchSize == 0) {
            subscription.request(batchSize);
        }
    }

    @Override
    public void onError(Throwable t) {
        t.printStackTrace();
    }

    @Override
    public void onComplete() {}
}
