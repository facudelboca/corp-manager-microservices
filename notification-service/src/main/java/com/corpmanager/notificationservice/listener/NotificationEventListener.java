package com.corpmanager.notificationservice.listener;

import com.corpmanager.notificationservice.config.RabbitMQConfig;
import com.corpmanager.notificationservice.dto.EmployeeEvent;
import com.corpmanager.notificationservice.service.NotificationMockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventListener {

    private final NotificationMockService notificationMockService;

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_EMPLOYEE_QUEUE)
    public void handleEmployeeEvent(EmployeeEvent event) {
        log.info("Received event from RabbitMQ in Notification Service: {}", event);
        notificationMockService.processEmployeeEvent(event);
    }
}
