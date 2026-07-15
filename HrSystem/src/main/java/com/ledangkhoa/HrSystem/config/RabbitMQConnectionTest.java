package com.ledangkhoa.HrSystem.config;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQConnectionTest implements CommandLineRunner {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQConnectionTest(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            rabbitTemplate.execute(channel -> {
                channel.queueDeclarePassive("amq.rabbitmq.reply-to");
                return null;
            });
            System.out.println("✅ Connected to RabbitMQ successfully");
        } catch (Exception e) {
            System.err.println("❌ Failed to connect to RabbitMQ");
            e.printStackTrace();
        }
    }
}
