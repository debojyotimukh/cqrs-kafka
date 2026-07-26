package com.example.cqrs.command;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

/**
 * COMMAND endpoints — write operations only.
 * Returns 202 Accepted because the state change is async (via Kafka).
 */
@RestController
@RequestMapping("/commands/orders")
@RequiredArgsConstructor
public class OrderCommandController {

    private final OrderCommandService commandService;

    @PostMapping
    public ResponseEntity<Map<String, String>> createOrder(@Valid @RequestBody CreateOrderCommand cmd) {
        String orderId = commandService.createOrder(cmd);
        return ResponseEntity
                .accepted()
                .location(URI.create("/queries/orders/" + orderId))
                .body(Map.of(
                        "orderId", orderId,
                        "status", "accepted",
                        "message", "Order creation event published. Query /queries/orders/" + orderId
                ));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Map<String, String>> cancelOrder(@PathVariable String orderId) {
        commandService.cancelOrder(orderId);
        return ResponseEntity
                .accepted()
                .body(Map.of(
                        "orderId", orderId,
                        "status", "accepted",
                        "message", "Order cancellation event published."
                ));
    }
}
