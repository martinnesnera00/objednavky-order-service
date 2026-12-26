package cz.objednavky.order.messaging;

import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class OrderEventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public static final String TOPIC = "orders";

    public OrderEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public SendResult<String, String> publishPing() {
        try {
            return kafkaTemplate.send(TOPIC,"ping " + Instant.now()).get(
                    5, TimeUnit.SECONDS
            );
        } catch (CancellationException | ExecutionException | KafkaException | TimeoutException e) {
            throw new EventPublishingException(
                    "Exception while publishing order event",
                    e
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new EventPublishingException(
                    "InterruptedException while publishing order event",
                    e
            );
        }
    }

}
