package org.n3gd0r.crm.crmsecurity.application.domain;

import lombok.RequiredArgsConstructor;
import org.n3gd0r.crm.crmsecurity.application.domain.exception.AuthenticationFailedException;
import org.n3gd0r.crm.crmsecurity.application.domain.exception.PasswordChangeFailedException;
import org.n3gd0r.crm.crmsecurity.application.domain.model.AuthenticatedUser;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.ChangePasswordCommand;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.LoginRequest;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.ChangePasswordUseCase;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.LogoutUseCase;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.MatchUserUseCase;
import org.n3gd0r.crm.crmsecurity.application.ports.out.LookupUserPort;
import org.n3gd0r.crm.crmsecurity.application.ports.out.UserCredentialsPort;
import org.n3gd0r.crm.crmsecurity.application.ports.out.UserEventsPort;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UserService implements MatchUserUseCase, ChangePasswordUseCase, LogoutUseCase {
    private final LookupUserPort lookup;
    private final UserCredentialsPort credentials;
    private final UserEventsPort events;
    private final TokenBlacklist blacklist;

    @Override
    public AuthenticatedUser match(LoginRequest request) {
        var response = lookup.match(request);
        if (response == null || !response.authenticated()) {
            throw new AuthenticationFailedException();
        }
        events.loggedIn(response.username(), response.role());
        return new AuthenticatedUser(response.username(), response.role());
    }

    @Override
    public void changePassword(ChangePasswordCommand command) {
        var response = credentials.changePassword(command);
        if (!response.changed()) {
            throw new PasswordChangeFailedException(response.error());
        }
        events.passwordChanged(command.username());
    }


    @Override
    public void logout(String jti, String subject, String role, Instant expiresAt) {
        blacklist.revoke(jti, expiresAt);
        events.loggedOut(subject, role);
    }
}
