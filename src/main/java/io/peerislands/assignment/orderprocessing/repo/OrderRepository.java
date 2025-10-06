package io.peerislands.assignment.orderprocessing.repo;

import io.peerislands.assignment.orderprocessing.domain.Order;
import io.peerislands.assignment.orderprocessing.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatus(OrderStatus status);
}
