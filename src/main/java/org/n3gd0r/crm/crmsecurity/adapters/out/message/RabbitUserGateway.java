package org.n3gd0r.crm.crmsecurity.adapters.out.message;

import lombok.RequiredArgsConstructor;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.ChangePasswordCommand;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.LoginRequest;
import org.n3gd0r.crm.crmsecurity.application.ports.out.ChangePasswordResponse;
import org.n3gd0r.crm.crmsecurity.application.ports.out.LookupUserPort;
import org.n3gd0r.crm.crmsecurity.application.ports.out.MatchUserResponse;
import org.n3gd0r.crm.crmsecurity.application.ports.out.UserCredentialsPort;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RabbitUserGateway implements LookupUserPort, UserCredentialsPort {
    private final RabbitTemplate rabbitTemplate;
    private final MessageProperties messageProperties;

    @Override
    public MatchUserResponse match(LoginRequest credentials) {
        return request("user.match", credentials);
    }

    @Override
    public ChangePasswordResponse changePassword(ChangePasswordCommand command) {
        return request("user.change-password", command);
    }

    private <T> T request(String routingKey, Object payload) {
        try {
            var response = rabbitTemplate.convertSendAndReceiveAsType(messageProperties.exchange(), routingKey, payload, new ParameterizedTypeReference<T>() {});
            if (response == null) {
                throw new MessagingException("gym-crm did not reply");
            }
            return response;
        } catch (AmqpException e) {
            throw new RuntimeException(e);
        }
    }
}
