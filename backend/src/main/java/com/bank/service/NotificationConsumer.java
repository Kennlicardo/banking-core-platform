package com.bank.service;
import com.bank.config.KafkaConfig;
import com.bank.event.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service @Slf4j
public class NotificationConsumer {
    /**
     * In production: inject email/SMS service (SES, Twilio).
     * This listener demonstrates async notification delivery via Kafka.
     */
    @KafkaListener(topics = KafkaConfig.TOPIC_NOTIFICATION_EVENTS, groupId = "notification-service")
    public void handleNotification(NotificationEvent event) {
        log.info("[NOTIFICATION] {} | {} → {} | Subject: {}",
            event.getChannel(), event.getUserId(), event.getEmail(), event.getSubject());
        // TODO: inject EmailService / SmsService and dispatch
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_FRAUD_ALERTS, groupId = "fraud-review-service")
    public void handleFraudAlert(com.bank.event.TransactionEvent event) {
        log.warn("[FRAUD ALERT] Tx {} flagged. Amount: {} from {}",
            event.getReferenceNumber(), event.getAmount(), event.getFromAccount());
        // TODO: trigger compliance workflow, block account if needed
    }
}
