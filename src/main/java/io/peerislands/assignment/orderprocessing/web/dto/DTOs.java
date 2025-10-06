package io.peerislands.assignment.orderprocessing.web.dto;

import io.peerislands.assignment.orderprocessing.domain.OrderStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public class DTOs {

    public record CreateOrderItem(
            @NotBlank String sku,
            @NotBlank String name,
            @Positive BigDecimal unitPrice,
            @Positive int quantity
    ) {}

    public record CreateOrderRequest(
            @NotBlank String customerName,
            @NotEmpty List<@NotNull CreateOrderItem> items
    ) {}

    public record OrderItemResponse(
            Long id, String sku, String name, BigDecimal unitPrice, int quantity, BigDecimal lineTotal
    ) {}

    public record OrderResponse(
            Long id,
            String customerName,
            OrderStatus status,
            List<OrderItemResponse> items,
            BigDecimal totalAmount
    ) {}

    public record UpdateStatusRequest(
            @NotNull OrderStatus status
    ) {}
}
