package com.example.cqrs.command;

import com.example.cqrs.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * COMMAND SIDE
 * Accepts commands, validates them, and publishes domain events to Kafka.
 * Does NOT touch the read DB — that's the query side's job.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderCommandService {

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @Value("${kafka.topics.order-events}")
    private String topic;

    public String createOrder(CreateOrderCommand cmd) {
        String orderId = UUID.randomUUID().toString();

        OrderEvent event = OrderEvent.builder()
                .orderId(orderId)
                .customerId(cmd.getCustomerId())
                .product(cmd.getProduct())
                .amount(cmd.getAmount())
                .eventType(OrderEvent.Type.ORDER_CREATED)
                .occurredAt(Instant.now())
                .build();

        kafkaTemplate.send(topic, orderId, event);
        log.info("Published ORDER_CREATED event for orderId={}", orderId);

        return orderId;
    }

    public void cancelOrder(String orderId) {
        OrderEvent event = OrderEvent.builder()
                .orderId(orderId)
                .eventType(OrderEvent.Type.ORDER_CANCELLED)
                .occurredAt(Instant.now())
                .build();

        kafkaTemplate.send(topic, orderId, event);
        log.info("Published ORDER_CANCELLED event for orderId={}", orderId);
    }
}
