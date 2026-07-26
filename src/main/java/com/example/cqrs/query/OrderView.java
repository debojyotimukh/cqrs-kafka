package com.example.cqrs.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * READ MODEL (Projection)
 * Kept in a separate H2 DB, updated only by the Kafka consumer.
 * Optimised for querying — completely independent of the write side.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_view")
public class OrderView {

    @Id
    private String orderId;
    private String customerId;
    private String product;
    private BigDecimal amount;
    private String status;      // CREATED | CANCELLED
    private Instant createdAt;
    private Instant updatedAt;
}
