package com.example.cqrs.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderViewRepository extends JpaRepository<OrderView, String> {
    List<OrderView> findByCustomerId(String customerId);
    List<OrderView> findByStatus(String status);
}
