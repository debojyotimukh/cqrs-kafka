package com.example.cqrs.query;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * QUERY endpoints — read operations only.
 * Reads from the denormalized read model, never from the command side.
 */
@RestController
@RequestMapping("/queries/orders")
@RequiredArgsConstructor
public class OrderQueryController {

    private final OrderQueryService queryService;

    @GetMapping
    public List<OrderView> getAllOrders() {
        return queryService.findAll();
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderView> getOrder(@PathVariable String orderId) {
        return queryService.findById(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public List<OrderView> getOrdersByCustomer(@PathVariable String customerId) {
        return queryService.findByCustomer(customerId);
    }

    @GetMapping("/status/{status}")
    public List<OrderView> getOrdersByStatus(@PathVariable String status) {
        return queryService.findByStatus(status);
    }
}
