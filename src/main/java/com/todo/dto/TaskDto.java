package com.todo.dto;

import com.todo.model.Task;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TaskDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {

        @NotBlank(message = "Title is required")
        private String title;

        private String description;

        private LocalDate dueDate;

        @NotNull(message = "User ID is required")
        private Long userId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateRequest {
        private String title;
        private String description;
        private LocalDate dueDate;
        private Task.TaskStatus status;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String title;
        private String description;
        private Task.TaskStatus status;
        private LocalDate dueDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Long userId;
        private String username;
    }

    // Sent through Kafka for daily notifications
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NotificationMessage {
        private Long userId;
        private String username;
        private String email;
        private Long taskId;
        private String taskTitle;
        private String taskDescription;
        private Task.TaskStatus taskStatus;
        private LocalDate dueDate;
        private String sentAt;
    }
}
