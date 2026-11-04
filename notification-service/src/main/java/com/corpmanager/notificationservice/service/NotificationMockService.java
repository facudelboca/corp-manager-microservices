package com.corpmanager.notificationservice.service;

import com.corpmanager.notificationservice.dto.EmployeeEvent;
import com.corpmanager.notificationservice.dto.NotificationLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class NotificationMockService {

    private final List<NotificationLog> history = Collections.synchronizedList(new ArrayList<>());

    public void processEmployeeEvent(EmployeeEvent event) {
        String subject;
        String message;

        if ("CREATED".equalsIgnoreCase(event.getEventType())) {
            subject = "Welcome to the Company, " + event.getName() + "!";
            message = String.format("Hi %s, welcome! You have been onboarded as '%s' in the '%s' department.",
                    event.getName(), event.getPosition(), 
                    event.getDepartmentName() != null ? event.getDepartmentName() : "General");
        } else {
            subject = "Employee Profile Updated: " + event.getName();
            message = String.format("Employee profile (id=%d, position=%s) was updated.", 
                    event.getId(), event.getPosition());
        }

        NotificationLog logEntry = NotificationLog.builder()
                .id(UUID.randomUUID().toString())
                .recipient(event.getName().toLowerCase().replace(" ", ".") + "@company.corp")
                .subject(subject)
                .message(message)
                .type("EMAIL_MOCK")
                .timestamp(LocalDateTime.now())
                .status("SENT")
                .build();

        history.add(0, logEntry);

        log.info("================================================================================");
        log.info("📬 [NOTIFICATION DISPATCHED - {}]", logEntry.getType());
        log.info("To: {}", logEntry.getRecipient());
        log.info("Subject: {}", logEntry.getSubject());
        log.info("Body: {}", logEntry.getMessage());
        log.info("Status: {}", logEntry.getStatus());
        log.info("================================================================================");
    }

    public List<NotificationLog> getNotificationHistory() {
        return new ArrayList<>(history);
    }
}
