package io.peerislands.assignment.orderprocessing.web.mapper;

import io.peerislands.assignment.orderprocessing.domain.Order;
import io.peerislands.assignment.orderprocessing.domain.OrderItem;
import io.peerislands.assignment.orderprocessing.web.dto.DTOs;
import java.util.stream.Collectors;

public class OrderMapper {

    public static DTOs.OrderResponse toResponse(Order order) {
        return new DTOs.OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getStatus(),
                (order.getItems() == null ? java.util.List.<OrderItem>of() : order.getItems())
                        .stream()
                        .map(i -> new DTOs.OrderItemResponse(
                                i.getId(), i.getSku(), i.getName(), i.getUnitPrice(),
                                i.getQuantity(), i.getLineTotal()
                        )).collect(Collectors.toList()),
                order.getTotalAmount()
        );
    }

}
