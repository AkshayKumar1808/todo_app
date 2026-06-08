package com.todo.scheduler;

import com.todo.dto.TaskDto;
import com.todo.kafka.NotificationProducer;
import com.todo.model.Task;
import com.todo.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyNotificationScheduler {

    private final TaskRepository taskRepository;
    private final NotificationProducer notificationProducer;

    /**
     * Fires every day at 8:00 AM server time.
     * Cron: second  minute  hour  day  month  weekday
     *
     * Change the time below to suit your timezone / requirement.
     * For testing you can set it to run every minute: "0 * * * * *"
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void sendDailyMorningNotifications() {
        log.info("🌅 [{}] Starting daily morning notification job...",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        List<Task> tasks = taskRepository.findAllPendingOrInProgressTasksWithUsers();

        if (tasks.isEmpty()) {
            log.info("ℹ️  No pending/in-progress tasks found. Nothing to notify.");
            return;
        }

        log.info("📋 Found {} task(s) to notify about.", tasks.size());

        String sentAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        for (Task task : tasks) {
            TaskDto.NotificationMessage message = TaskDto.NotificationMessage.builder()
                    .userId(task.getUser().getId())
                    .username(task.getUser().getUsername())
                    .email(task.getUser().getEmail())
                    .taskId(task.getId())
                    .taskTitle(task.getTitle())
                    .taskDescription(task.getDescription())
                    .taskStatus(task.getStatus())
                    .dueDate(task.getDueDate())
                    .sentAt(sentAt)
                    .build();

            notificationProducer.sendTaskNotification(message);
        }

        log.info("✅ Daily notification job complete. {} message(s) pushed to Kafka.", tasks.size());
    }

    /**
     * Convenience method: trigger notifications manually via API for testing.
     */
    public void triggerManually() {
        log.info("🔧 Manual trigger: running daily notification job now...");
        sendDailyMorningNotifications();
    }
}
