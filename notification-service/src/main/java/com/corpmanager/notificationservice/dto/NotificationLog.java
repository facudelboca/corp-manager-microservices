package com.corpmanager.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLog {
    private String id;
    private String recipient;
    private String subject;
    private String message;
    private String type; // EMAIL, PUSH, SLACK
    private LocalDateTime timestamp;
    private String status;
}
