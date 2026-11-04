package com.corpmanager.organizationservice.service;

import com.corpmanager.organizationservice.config.RabbitMQConfig;
import com.corpmanager.organizationservice.event.EmployeeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishEmployeeEvent(EmployeeEvent event) {
        String routingKey = RabbitMQConfig.EMPLOYEE_ROUTING_KEY_PREFIX + event.getEventType().toLowerCase();
        log.info("Publishing event to exchange '{}' with routing key '{}': {}", 
                RabbitMQConfig.EXCHANGE_NAME, routingKey, event);
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, routingKey, event);
        } catch (Exception e) {
            log.error("Failed to publish employee event: {}", e.getMessage(), e);
        }
    }
}
