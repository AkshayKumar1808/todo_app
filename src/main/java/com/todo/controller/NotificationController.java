package com.todo.controller;

import com.todo.scheduler.DailyNotificationScheduler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final DailyNotificationScheduler scheduler;

    /**
     * POST /api/notifications/trigger
     * Manually fires the daily notification job — useful for testing
     * without waiting for 8 AM.
     */
    @PostMapping("/trigger")
    public ResponseEntity<?> triggerNow() {
        scheduler.triggerManually();
        return ResponseEntity.ok(Map.of(
                "message", "Daily notification job triggered manually. Check logs for Kafka output."
        ));
    }
}
