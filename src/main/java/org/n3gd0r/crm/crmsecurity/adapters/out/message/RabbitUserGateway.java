package org.n3gd0r.crm.crmsecurity.adapters.out.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.ChangePasswordCommand;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.LoginRequest;
import org.n3gd0r.crm.crmsecurity.application.ports.out.ChangePasswordResponse;
import org.n3gd0r.crm.crmsecurity.application.ports.out.LookupUserPort;
import org.n3gd0r.crm.crmsecurity.application.ports.out.MatchUserResponse;
import org.n3gd0r.crm.crmsecurity.application.ports.out.UserCredentialsPort;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitUserGateway implements LookupUserPort, UserCredentialsPort {
    private final RabbitTemplate rabbitTemplate;
    private final TopicExchange requestsExchange;
    @Value("${gym.crm.messaging.routing-keys.user-change}")
    private String changeRoutingKey;
    @Value("${gym.crm.messaging.routing-keys.user-match}")
    private String matchRoutingKey;

    @Override
    public MatchUserResponse match(LoginRequest credentials) {
        return request(
                matchRoutingKey,
                credentials,
                new ParameterizedTypeReference<>() {
                });
    }

    @Override
    public ChangePasswordResponse changePassword(ChangePasswordCommand command) {
        return request(
                changeRoutingKey,
                command,
                new ParameterizedTypeReference<>() {
                });
    }

    private <T> T request(String routingKey, Object payload, ParameterizedTypeReference<T> type) {
        var response = rabbitTemplate.convertSendAndReceiveAsType(requestsExchange.getName(), routingKey, payload, type);
        if (response == null) {
            throw new MessagingException("gym-service did not reply");
        }
        return response;
    }
}
