package org.example.test.order;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private static final int MAX_ORDERS = 100;

    private Order[] orders = {
            new Order(1, "Keyboard", 1),
            new Order(2, "Mouse", 2),
            new Order(3, "Monitor", 1),
            new Order(4, "Webcam", 2),
            new Order(5, "Headphones", 1)
    };
    private int nextId = orders.length + 1;

    public synchronized Order create(String product, int quantity) {
        if (nextId > MAX_ORDERS) {
            throw new IllegalStateException("Order storage is full");
        }
        orders = Arrays.copyOf(orders, nextId);
        Order order = new Order(nextId++, product, quantity);
        int storageIndex = Math.toIntExact(order.id() - nextId + 1);
        orders[storageIndex] = order;
        return order;
    }

    public synchronized List<Order> findAll() {
        return Arrays.stream(orders).filter(Objects::nonNull).toList();
    }

    public synchronized Optional<Order> findById(long id) {
        return Arrays.stream(orders)
                .filter(Objects::nonNull)
                .filter(order -> order.id() == id)
                .findFirst();
    }
}
