package com.convergeNG.user_service.configs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.Connection;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import java.net.InetSocketAddress;
import java.net.Socket;

@Configuration
public class RabbitMQConfig {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMQConfig.class);

    public static final String EMAIL_QUEUE = "email.queue";
    public static final String EMAIL_DLQ = "email.dlq";

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(EMAIL_QUEUE)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", EMAIL_DLQ)
                .withArgument("x-message-ttl", 300000)
                .build();
    }

    @Bean
    public Queue emailDlq() {
        return QueueBuilder.durable(EMAIL_DLQ).build();
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Attempts to connect to RabbitMQ, returns dummy factory if unavailable.
     */
    @Lazy
    @Bean
    public ConnectionFactory connectionFactory() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("localhost", 5672), 1500);
            logger.info("✅ RabbitMQ connection verified at localhost:5672");

            CachingConnectionFactory factory = new CachingConnectionFactory("localhost");
            factory.setPort(5672);
            factory.setUsername("guest");
            factory.setPassword("guest");
            return factory;
        } catch (Exception e) {
            logger.warn("⚠️ RabbitMQ is not available ({}). Using dummy connection.", e.getMessage());
            return new NoOpConnectionFactory();
        }
    }

    /**
     * RabbitTemplate is always created (even if dummy), so app never fails startup.
     */
    @Lazy
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        logger.info("✅ RabbitTemplate initialized (may be dummy if RabbitMQ unavailable)");
        return template;
    }

    @Lazy
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setConcurrentConsumers(2);
        factory.setMaxConcurrentConsumers(5);
        return factory;
    }

    /**
     * Dummy fallback connection factory — prevents app from failing if RabbitMQ is down.
     */
    static class NoOpConnectionFactory implements ConnectionFactory {
        @Override
        public Connection createConnection() {
            logger.warn("⚠️ Using NoOpConnection — RabbitMQ is offline.");
            return null;
        }

        @Override
        public void addConnectionListener(ConnectionListener listener) {
            // No-op
        }

        @Override
        public boolean removeConnectionListener(ConnectionListener listener) {
            return false;
        }

        @Override
        public void clearConnectionListeners() {
            // No-op
        }

        @Override
        public String getHost() {
            return "noop";
        }

        @Override
        public int getPort() {
            return -1;
        }

        @Override
        public String getVirtualHost() {
            return "/";
        }

        @Override
        public String getUsername() {
            return "noop";
        }
    }
}

