package org.n3gd0r.crm.crmsecurity.application.ports.out;

import org.n3gd0r.crm.crmsecurity.application.domain.model.AuthenticatedUser;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.LoginRequest;

public interface LookupUserPort {
    MatchUserResponse match(LoginRequest credentials);
}
