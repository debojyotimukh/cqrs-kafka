package com.example.cqrs;

import com.example.cqrs.command.CreateOrderCommand;
import com.example.cqrs.query.OrderView;
import com.example.cqrs.query.OrderViewRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@EmbeddedKafka(partitions = 1, topics = {"order-events"})
class OrderCqrsIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired OrderViewRepository repository;

    @Test
    void createOrder_publishesEvent_andUpdatesReadModel() throws Exception {
        CreateOrderCommand cmd = new CreateOrderCommand();
        cmd.setCustomerId("cust-1");
        cmd.setProduct("Laptop");
        cmd.setAmount(BigDecimal.valueOf(999.99));

        String response = mvc.perform(post("/commands/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(cmd)))
                .andExpect(status().isAccepted())
                .andReturn().getResponse().getContentAsString();

        String orderId = mapper.readTree(response).get("orderId").asText();

        // Wait for Kafka consumer to update the read model
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            OrderView view = repository.findById(orderId).orElseThrow();
            assertThat(view.getStatus()).isEqualTo("CREATED");
            assertThat(view.getProduct()).isEqualTo("Laptop");
        });
    }
}
