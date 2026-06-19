package com.bank.config;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    public static final String TOPIC_TRANSACTION_EVENTS = "banking.transaction.events";
    public static final String TOPIC_NOTIFICATION_EVENTS = "banking.notification.events";
    public static final String TOPIC_FRAUD_ALERTS = "banking.fraud.alerts";

    @Bean public NewTopic transactionTopic() {
        return TopicBuilder.name(TOPIC_TRANSACTION_EVENTS).partitions(6).replicas(2).build();
    }
    @Bean public NewTopic notificationTopic() {
        return TopicBuilder.name(TOPIC_NOTIFICATION_EVENTS).partitions(3).replicas(2).build();
    }
    @Bean public NewTopic fraudTopic() {
        return TopicBuilder.name(TOPIC_FRAUD_ALERTS).partitions(3).replicas(2).build();
    }
}
