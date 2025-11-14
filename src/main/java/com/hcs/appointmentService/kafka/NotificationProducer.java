package com.hcs.appointmentService.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendNotification(String topic, Map<String, Object> event) {
        try {
            kafkaTemplate.send(topic, event);
            log.info("Notification sent to topic: {}", topic);
        } catch (Exception e) {
            log.error("Error sending notification to topic: {}", topic, e);
        }
    }
}

