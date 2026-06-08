package com.todo.repository;

import com.todo.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserId(Long userId);

    // Fixed: use string value instead of enum path
    @Query("SELECT t FROM Task t JOIN FETCH t.user WHERE t.status != 'COMPLETED'")
    List<Task> findAllPendingOrInProgressTasksWithUsers();
}