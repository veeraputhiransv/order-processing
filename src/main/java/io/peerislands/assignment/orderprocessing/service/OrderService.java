package io.peerislands.assignment.orderprocessing.service;

import io.peerislands.assignment.orderprocessing.domain.Order;
import io.peerislands.assignment.orderprocessing.domain.OrderItem;
import io.peerislands.assignment.orderprocessing.domain.OrderStatus;
import io.peerislands.assignment.orderprocessing.repo.OrderRepository;
import io.peerislands.assignment.orderprocessing.web.dto.DTOs;
import io.peerislands.assignment.orderprocessing.web.error.NotFoundException;
import io.peerislands.assignment.orderprocessing.web.error.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order create(DTOs.CreateOrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new BadRequestException("Order must contain at least one item");
        }
        Order order = Order.builder()
                .customerName(request.customerName())
                .status(OrderStatus.PENDING)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (DTOs.CreateOrderItem reqItem : request.items()) {
            BigDecimal line = reqItem.unitPrice().multiply(BigDecimal.valueOf(reqItem.quantity()));
            total = total.add(line);
            OrderItem item = OrderItem.builder()
                    .sku(reqItem.sku())
                    .name(reqItem.name())
                    .unitPrice(reqItem.unitPrice())
                    .quantity(reqItem.quantity())
                    .lineTotal(line)
                    .build();
            order.addItem(item);
        }
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new NotFoundException("Order %d not found".formatted(id)));
    }

    @Transactional(readOnly = true)
    public List<Order> list(OrderStatus status) {
        if (status == null) return orderRepository.findAll();
        return orderRepository.findByStatus(status);
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus newStatus) {
        Order order = getById(id);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot change status of a cancelled order");
        }
        if (order.getStatus() == OrderStatus.DELIVERED && newStatus != OrderStatus.DELIVERED) {
            throw new BadRequestException("Delivered orders cannot change status");
        }
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancel(Long id) {
        Order order = getById(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BadRequestException("Only PENDING orders can be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}
