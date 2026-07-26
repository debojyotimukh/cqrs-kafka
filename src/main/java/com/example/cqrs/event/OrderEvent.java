package com.example.cqrs.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {

    public enum Type { ORDER_CREATED, ORDER_CANCELLED }

    private String orderId;
    private String customerId;
    private String product;
    private BigDecimal amount;
    private Type eventType;
    private Instant occurredAt;
}
