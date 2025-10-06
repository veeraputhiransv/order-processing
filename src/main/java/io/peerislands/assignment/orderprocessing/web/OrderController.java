package io.peerislands.assignment.orderprocessing.web;

import io.peerislands.assignment.orderprocessing.domain.Order;
import io.peerislands.assignment.orderprocessing.domain.OrderStatus;
import io.peerislands.assignment.orderprocessing.service.OrderService;
import io.peerislands.assignment.orderprocessing.web.dto.DTOs;
import io.peerislands.assignment.orderprocessing.web.mapper.OrderMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<DTOs.OrderResponse> create(@Valid @RequestBody DTOs.CreateOrderRequest request) {
        Order saved = orderService.create(request);
        return ResponseEntity
                .created(URI.create("/api/orders/" + saved.getId()))
                .body(OrderMapper.toResponse(saved));
    }

    @GetMapping("{id}")
    public DTOs.OrderResponse byId(@PathVariable("id") Long id) {
        return OrderMapper.toResponse(orderService.getById(id));
    }

    @GetMapping
    public List<DTOs.OrderResponse> list(@RequestParam(value = "status", required = false) OrderStatus status) {
        return orderService.list(status).stream().map(OrderMapper::toResponse).toList();
    }

    @PatchMapping("{id}/status")
    public DTOs.OrderResponse updateStatus(@PathVariable("id") Long id, @Valid @RequestBody DTOs.UpdateStatusRequest req) {
        return OrderMapper.toResponse(orderService.updateStatus(id, req.status()));
    }

    @PostMapping("{id}/cancel")
    public DTOs.OrderResponse cancel(@PathVariable("id") Long id) {
        return OrderMapper.toResponse(orderService.cancel(id));
    }
}
