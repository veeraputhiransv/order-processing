package io.peerislands.assignment.orderprocessing.service;

import io.peerislands.assignment.orderprocessing.domain.Order;
import io.peerislands.assignment.orderprocessing.domain.OrderStatus;
import io.peerislands.assignment.orderprocessing.repo.OrderRepository;
import io.peerislands.assignment.orderprocessing.web.dto.DTOs;
import io.peerislands.assignment.orderprocessing.web.error.BadRequestException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Test
    void create_sumsTotals_and_setsPending() {
        OrderRepository repo = mock(OrderRepository.class);
        when(repo.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));
        OrderService svc = new OrderService(repo);

        DTOs.CreateOrderRequest req = new DTOs.CreateOrderRequest("Alice", List.of(
                new DTOs.CreateOrderItem("SKU1","Pen", new BigDecimal("10.00"), 2),
                new DTOs.CreateOrderItem("SKU2","Book", new BigDecimal("30.00"), 1)
        ));

        Order saved = svc.create(req);
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("50.00");
        assertThat(saved.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(saved.getItems()).hasSize(2);
    }

    @Test
    void cancel_onlyWhenPending() {
        OrderRepository repo = mock(OrderRepository.class);
        OrderService svc = new OrderService(repo);
        Order order = Order.builder().id(1L).customerName("Bob").status(OrderStatus.PROCESSING).build();
        when(repo.findById(1L)).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> svc.cancel(1L)).isInstanceOf(BadRequestException.class);
    }
}
