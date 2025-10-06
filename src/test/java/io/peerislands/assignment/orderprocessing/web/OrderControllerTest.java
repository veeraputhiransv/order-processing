package io.peerislands.assignment.orderprocessing.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.peerislands.assignment.orderprocessing.domain.Order;
import io.peerislands.assignment.orderprocessing.domain.OrderStatus;
import io.peerislands.assignment.orderprocessing.service.OrderService;
import io.peerislands.assignment.orderprocessing.web.dto.DTOs;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = OrderController.class)
class OrderControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @MockBean OrderService orderService;

    @Test
    void create_returns201() throws Exception {
        Order mock = Order.builder().id(1L).customerName("Alice").status(OrderStatus.PENDING)
                .totalAmount(new BigDecimal("10.00")).build();
        when(orderService.create(any())).thenReturn(mock);

        DTOs.CreateOrderRequest req = new DTOs.CreateOrderRequest("Alice", List.of(
                new DTOs.CreateOrderItem("S","N", new BigDecimal("10.00"), 1)
        ));
        mvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/1"));
    }
}
