package com.bank.service;
import com.bank.config.KafkaConfig;
import com.bank.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Slf4j
public class KafkaEventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishTransaction(TransactionEvent event) {
        kafkaTemplate.send(KafkaConfig.TOPIC_TRANSACTION_EVENTS, event.getReferenceNumber(), event)
            .whenComplete((r, ex) -> {
                if (ex != null) log.error("Failed to publish transaction event", ex);
                else log.debug("Published transaction event: {}", event.getReferenceNumber());
            });
    }

    public void publishNotification(NotificationEvent event) {
        kafkaTemplate.send(KafkaConfig.TOPIC_NOTIFICATION_EVENTS, event.getUserId().toString(), event);
    }

    public void publishFraudAlert(TransactionEvent event) {
        kafkaTemplate.send(KafkaConfig.TOPIC_FRAUD_ALERTS, event.getReferenceNumber(), event);
    }
}
