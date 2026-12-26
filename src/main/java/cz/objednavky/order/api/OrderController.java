package cz.objednavky.order.api;

import cz.objednavky.order.messaging.EventPublishingException;
import cz.objednavky.order.messaging.OrderEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.support.SendResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {
    private final OrderEventPublisher orderEventPublisher;
    Logger logger = LoggerFactory.getLogger(OrderController.class);

    public OrderController(OrderEventPublisher orderEventPublisher) {
        this.orderEventPublisher = orderEventPublisher;
    }

    @PostMapping("/ping")
    public ResponseEntity<String> ping() {
        try {
            SendResult<String, String> result = orderEventPublisher.publishPing();
            String response = "Partition: " +
                    result.getRecordMetadata().partition() +
                    ", Offset: " +
                    result.getRecordMetadata().offset();
            return ResponseEntity.ok(response);
        } catch (
                EventPublishingException e
        ) {
            logger.warn("Error while publishing Ping", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                    "Error while publishing order event"
            );
        }
    }

}
