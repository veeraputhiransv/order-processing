package io.peerislands.assignment.orderprocessing.jobs;

import io.peerislands.assignment.orderprocessing.domain.Order;
import io.peerislands.assignment.orderprocessing.domain.OrderStatus;
import io.peerislands.assignment.orderprocessing.repo.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class PendingToProcessingJob {

    private static final Logger log = LoggerFactory.getLogger(PendingToProcessingJob.class);
    private final OrderRepository orderRepository;

    public PendingToProcessingJob(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Runs every 5 minutes
    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void run() {
        List<Order> pendings = orderRepository.findByStatus(OrderStatus.PENDING);
        if (pendings.isEmpty()) return;
        pendings.forEach(o -> o.setStatus(OrderStatus.PROCESSING));
        orderRepository.saveAll(pendings);
        log.info("Auto-updated {} orders from PENDING to PROCESSING", pendings.size());
    }
}
