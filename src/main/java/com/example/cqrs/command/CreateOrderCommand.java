package com.example.cqrs.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateOrderCommand {

    @NotBlank(message = "customerId is required")
    private String customerId;

    @NotBlank(message = "product is required")
    private String product;

    @NotNull
    @Positive(message = "amount must be positive")
    private BigDecimal amount;
}
