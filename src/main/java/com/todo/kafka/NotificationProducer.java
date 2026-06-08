package com.todo.kafka;

import com.todo.dto.TaskDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, TaskDto.NotificationMessage> kafkaTemplate;

    @Value("${kafka.topic.task-notification}")
    private String notificationTopic;

    public void sendTaskNotification(TaskDto.NotificationMessage message) {
        String key = "user-" + message.getUserId();

        try {
            kafkaTemplate.send(notificationTopic, key, message).get();
            log.info("Notification sent for user '{}', task '{}'",
                    message.getUsername(), message.getTaskTitle());
        } catch (Exception ex) {
            log.error("Failed to send notification for user '{}', task '{}': {}",
                    message.getUsername(), message.getTaskTitle(), ex.getMessage());
        }
    }
}