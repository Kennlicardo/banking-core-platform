package com.bank.event;
import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class NotificationEvent {
    private UUID userId;
    private String email;
    private String channel;  // EMAIL | SMS | PUSH
    private String template;
    private String subject;
    private String message;
}
