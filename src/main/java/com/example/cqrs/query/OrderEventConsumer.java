package com.example.cqrs.query;

import com.example.cqrs.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * QUERY SIDE — Kafka Consumer (Event Projector)
 *
 * Listens to domain events and maintains the read model (OrderView).
 * This is the bridge between the command side and the query side.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final OrderViewRepository repository;

    @Transactional
    @KafkaListener(topics = "${kafka.topics.order-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void handle(OrderEvent event) {
        log.info("Received event: type={} orderId={}", event.getEventType(), event.getOrderId());

        switch (event.getEventType()) {
            case ORDER_CREATED -> handleOrderCreated(event);
            case ORDER_CANCELLED -> handleOrderCancelled(event);
            default -> log.warn("Unknown event type: {}", event.getEventType());
        }
    }

    private void handleOrderCreated(OrderEvent event) {
        OrderView view = OrderView.builder()
                .orderId(event.getOrderId())
                .customerId(event.getCustomerId())
                .product(event.getProduct())
                .amount(event.getAmount())
                .status("CREATED")
                .createdAt(event.getOccurredAt())
                .updatedAt(event.getOccurredAt())
                .build();

        repository.save(view);
        log.info("Read model updated: ORDER_CREATED orderId={}", event.getOrderId());
    }

    private void handleOrderCancelled(OrderEvent event) {
        repository.findById(event.getOrderId()).ifPresentOrElse(view -> {
            view.setStatus("CANCELLED");
            view.setUpdatedAt(Instant.now());
            repository.save(view);
            log.info("Read model updated: ORDER_CANCELLED orderId={}", event.getOrderId());
        }, () -> log.warn("Order not found in read model: {}", event.getOrderId()));
    }
}
