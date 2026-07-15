package com.ledangkhoa.HrSystem.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration

public class RabbitMQConfig {
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter converter) {

        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    // Dinh nghia Exchange va Queue

    ///  Audit exchange and queue
    @Bean
    public TopicExchange auditExchange() {
        return new TopicExchange("audit.exchange");
    }

    @Bean
    public Queue employeeActionLogQueue() {
        return new Queue("employee_action", true);
    }
    @Bean
    public Binding employeeActionBinding() {
        return BindingBuilder
                .bind(employeeActionLogQueue())
                .to(auditExchange())
                .with("employee.action");
    }

    @Bean
    public Queue authActionLogQueue() {
        return new Queue("auth_action", true);
    }
    @Bean
    public Binding authActionBinding() {
        return BindingBuilder
                .bind(authActionLogQueue())
                .to(auditExchange())
                .with("auth.action");
    }

    /// Late request exchange and queue
    @Bean
    public TopicExchange lateRequestExchange() {
        return new TopicExchange("late.exchange");
    }

    @Bean
    public Queue lateRequestActionQueue() {
        return new Queue("late_action", true);
    }

    @Bean
    public Binding lateRequestActionBinding() {
        return BindingBuilder
                .bind(lateRequestActionQueue())
                .to(lateRequestExchange())
                .with("late.action");
    }

    /// Attendance exchange and queue
    @Bean
    public TopicExchange attendanceExchange() {
        return new TopicExchange("attendance.exchange");
    }

    @Bean
    public Queue attendanceQueue() {
        return new Queue("attendance_action", true);
    }

    @Bean
    public Binding attendanceActionBinding() {
        return BindingBuilder
                .bind(attendanceQueue())
                .to(attendanceExchange())
                .with("attendance.action");
    }
}
