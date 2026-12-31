package org.n3gd0r.crm.crmsecurity.application.domain;

import org.junit.jupiter.api.Test;
import org.n3gd0r.crm.crmsecurity.application.domain.exception.AuthenticationFailedException;
import org.n3gd0r.crm.crmsecurity.application.domain.exception.PasswordChangeFailedException;
import org.n3gd0r.crm.crmsecurity.application.domain.model.AuthenticatedUser;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.ChangePasswordCommand;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.LoginRequest;
import org.n3gd0r.crm.crmsecurity.application.ports.out.*;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class UserServiceTest {
    private final LookupUserPort lookup = mock(LookupUserPort.class);
    private final UserCredentialsPort credentials = mock(UserCredentialsPort.class);
    private final UserEventsPort events = mock(UserEventsPort.class);
    private final TokenBlacklist blacklist = mock(TokenBlacklist.class);
    private final UserService service = new UserService(lookup, credentials, events, blacklist);

    @Test
    void matchReturnsAuthenticatedUserAndPublishesLoginEvent() {
        when(lookup.match(any())).thenReturn(MatchUserResponse.ok("Foo.Bar", "TRAINEE"));

        assertThat(service.match(new LoginRequest("Foo.Bar", "secret")))
                .isEqualTo(new AuthenticatedUser("Foo.Bar", "TRAINEE"));
    }

    @Test
    void matchThrowsWhenCredentialsAreDenied() {
        when(lookup.match(any())).thenReturn(MatchUserResponse.denied());

        assertThatThrownBy(() -> service.match(new LoginRequest("John.Smith", "wrong")))
                .isInstanceOf(AuthenticationFailedException.class);
        verifyNoInteractions(events, blacklist);
    }

    @Test
    void changePasswordPublishesEventOnlyWhenChanged() {
        when(credentials.changePassword(any())).thenReturn(ChangePasswordResponse.failed("nope"));
        assertThatThrownBy(() -> service.changePassword(
                new ChangePasswordCommand("John.Smith", "old", "new")))
                .isInstanceOf(PasswordChangeFailedException.class);
        verifyNoInteractions(events);

        when(credentials.changePassword(any())).thenReturn(ChangePasswordResponse.ok());
        service.changePassword(new ChangePasswordCommand("John.Smith", "old", "new"));
        verify(events).passwordChanged("John.Smith");
    }

    @Test
    void logoutRevokesTokenAndPublishesEvent() {
        var expiresAt = Instant.now().plusSeconds(60);

        service.logout("jti-1", "John.Smith", "TRAINER", expiresAt);

        verify(blacklist).revoke("jti-1", expiresAt);
        verify(events).loggedOut("John.Smith", "TRAINER");
    }
}
