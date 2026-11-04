package com.corpmanager.notificationservice.controller;

import com.corpmanager.notificationservice.dto.NotificationLog;
import com.corpmanager.notificationservice.service.NotificationMockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationMockService notificationMockService;

    @GetMapping("/history")
    public ResponseEntity<List<NotificationLog>> getHistory() {
        return ResponseEntity.ok(notificationMockService.getNotificationHistory());
    }
}
