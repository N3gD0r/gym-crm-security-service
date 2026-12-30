package org.n3gd0r.crm.crmsecurity.adapters.out.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.n3gd0r.crm.crmsecurity.application.domain.model.LoggedInEvent;
import org.n3gd0r.crm.crmsecurity.application.domain.model.LoggedOutEvent;
import org.n3gd0r.crm.crmsecurity.application.domain.model.PasswordChanged;
import org.n3gd0r.crm.crmsecurity.application.ports.out.UserEventsPort;
import org.slf4j.MDC;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitUserEventPublisher implements UserEventsPort {
    private final RabbitTemplate rabbitTemplate;
    private final TopicExchange eventsExchange;

    @Override
    public void loggedIn(String username, String role) {
        publish("user.login", new LoggedInEvent(username, role));
    }

    @Override
    public void loggedOut(String username, String role) {
        publish("user.logout", new LoggedOutEvent(username, role));
    }

    @Override
    public void passwordChanged(String username) {
        publish("user.password-changed", new PasswordChanged(username));
    }

    private void publish(String eventType, Object payload) {
        var envelope = new EventEnvelope(UUID.randomUUID().toString(), eventType, "gym-crm-security", MDC.get("transactionId"), Instant.now(), payload);
        try {
            rabbitTemplate.convertAndSend(eventsExchange.getName(), eventType, envelope);
        } catch (AmqpException e) {
            log.error("Failed to publish event {}: {}", eventType, e.getMessage());
        }
    }
}
