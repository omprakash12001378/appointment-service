package com.hcs.appointmentService.service;

import com.hcs.appointmentService.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducerService {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;
    private static final String TOPIC = "notification-events";

    public void sendNotification(NotificationEvent event) {
        try {
            log.info("Sending notification event: {} to {}", event.getEventType(), event.getRecipientEmail());
            kafkaTemplate.send(TOPIC, event);
            log.info("Notification event sent successfully");
        } catch (Exception e) {
            log.error("Error sending notification event", e);
        }
    }
}

