package com.todo.kafka;

import com.todo.dto.TaskDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationConsumer {

    @KafkaListener(
            topics = "${kafka.topic.task-notification}",
            groupId = "todo-notification-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeTaskNotification(
            @Payload TaskDto.NotificationMessage message,
            @Header("kafka_receivedPartitionId") int partition,
            @Header("kafka_offset") long offset
    ) {
        log.info("========================================");
        log.info("DAILY MORNING NOTIFICATION RECEIVED");
        log.info("Partition : {}, Offset: {}", partition, offset);
        log.info("To User   : {} ({})", message.getUsername(), message.getEmail());
        log.info("Task      : [{}] {}", message.getTaskStatus(), message.getTaskTitle());
        if (message.getTaskDescription() != null) {
            log.info("Desc      : {}", message.getTaskDescription());
        }
        if (message.getDueDate() != null) {
            log.info("Due Date  : {}", message.getDueDate());
        }
        log.info("Sent At   : {}", message.getSentAt());
        log.info("========================================");
    }
}