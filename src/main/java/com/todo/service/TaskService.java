package com.todo.service;

import com.todo.dto.TaskDto;
import com.todo.model.Task;
import com.todo.model.User;
import com.todo.repository.TaskRepository;
import com.todo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Transactional
    public TaskDto.Response createTask(TaskDto.CreateRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + request.getUserId()));

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .status(Task.TaskStatus.PENDING)
                .user(user)
                .build();

        Task saved = taskRepository.save(task);
        log.info("Task '{}' created for user '{}'", saved.getTitle(), user.getUsername());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TaskDto.Response> getTasksByUser(Long userId) {
        return taskRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TaskDto.Response getTaskById(Long taskId) {
        Task task = findTask(taskId);
        return toResponse(task);
    }

    @Transactional
    public TaskDto.Response updateTask(Long taskId, TaskDto.UpdateRequest request) {
        Task task = findTask(taskId);

        if (request.getTitle() != null)       task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getDueDate() != null)     task.setDueDate(request.getDueDate());
        if (request.getStatus() != null)      task.setStatus(request.getStatus());

        Task updated = taskRepository.save(task);
        log.info("Task '{}' updated (status={})", updated.getTitle(), updated.getStatus());
        return toResponse(updated);
    }

    @Transactional
    public void deleteTask(Long taskId) {
        Task task = findTask(taskId);
        taskRepository.delete(task);
        log.info("Task '{}' deleted.", task.getTitle());
    }

    // ── Helpers ────────────────────────────────────────────
    private Task findTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with id: " + taskId));
    }

    private TaskDto.Response toResponse(Task task) {
        return TaskDto.Response.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .userId(task.getUser().getId())
                .username(task.getUser().getUsername())
                .build();
    }
}
