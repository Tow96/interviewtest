package org.example.test.order;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    static final int MAX_PRODUCT_LENGTH = 255;
    static final int MAX_QUANTITY = 1000;

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public Order create(CreateOrderRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        String product = request.product() == null ? "" : request.product().trim();
        if (product.isEmpty()) {
            throw new IllegalArgumentException("Product is required");
        }
        if (product.length() > MAX_PRODUCT_LENGTH) {
            throw new IllegalArgumentException("Product must be at most " + MAX_PRODUCT_LENGTH + " characters");
        }
        if (request.quantity() < 1 || request.quantity() > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY);
        }
        return repository.create(product, request.quantity());
    }

    public List<Order> findAll() {
        return repository.findAll();
    }

    public Optional<Order> findById(long id) {
        if (id < 1) {
            throw new IllegalArgumentException("Order id must be positive");
        }
        return repository.findById(id);
    }
}
