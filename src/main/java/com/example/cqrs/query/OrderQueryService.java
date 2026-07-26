package com.example.cqrs.query;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * QUERY SIDE — reads only from the read model.
 * Never touches the command side or publishes events.
 */
@Service
@RequiredArgsConstructor
public class OrderQueryService {

    private final OrderViewRepository repository;

    public Optional<OrderView> findById(String orderId) {
        return repository.findById(orderId);
    }

    public List<OrderView> findAll() {
        return repository.findAll();
    }

    public List<OrderView> findByCustomer(String customerId) {
        return repository.findByCustomerId(customerId);
    }

    public List<OrderView> findByStatus(String status) {
        return repository.findByStatus(status.toUpperCase());
    }
}
