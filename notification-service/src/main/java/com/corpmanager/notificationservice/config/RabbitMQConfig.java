package com.corpmanager.notificationservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "organization.exchange";
    public static final String NOTIFICATION_EMPLOYEE_QUEUE = "notification.employee.queue";
    public static final String ROUTING_PATTERN = "employee.#";

    @Bean
    public TopicExchange organizationExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue notificationEmployeeQueue() {
        return QueueBuilder.durable(NOTIFICATION_EMPLOYEE_QUEUE).build();
    }

    @Bean
    public Binding notificationEmployeeBinding(Queue notificationEmployeeQueue, TopicExchange organizationExchange) {
        return BindingBuilder.bind(notificationEmployeeQueue).to(organizationExchange).with(ROUTING_PATTERN);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
