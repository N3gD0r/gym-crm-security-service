package org.n3gd0r.crm.crmsecurity.adapters.in.rabbit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.n3gd0r.crm.crmsecurity.application.domain.JwtTokenService;
import org.n3gd0r.crm.crmsecurity.application.domain.exception.AuthenticationFailedException;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.LoginRequest;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.MatchUserUseCase;
import org.n3gd0r.crm.crmsecurity.application.ports.out.IssueTokenResponse;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class IssueTokenListener {
    private final MatchUserUseCase matchUserUseCase;
    private final JwtTokenService jwtTokenService;

    @RabbitListener(queues = "${gym.crm.messaging.queue}")
    public IssueTokenResponse onIssue(LoginRequest request) {
        try {
            var user = matchUserUseCase.match(request);
            var jwt = jwtTokenService.issue(user);
            long expiresIn = Math.max(Duration.between(Instant.now(), jwt.getExpiresAt()).toSeconds(), 0);
            return new IssueTokenResponse(jwt.getTokenValue(), "Bearer", expiresIn);
        } catch (AuthenticationFailedException e) {
            log.warn("Token issuance denied for {} : {}", request.username(), e.getMessage());
            return IssueTokenResponse.denied();
        }
    }
}
