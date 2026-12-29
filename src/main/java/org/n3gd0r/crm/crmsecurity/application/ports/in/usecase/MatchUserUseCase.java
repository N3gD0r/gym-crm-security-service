package org.n3gd0r.crm.crmsecurity.application.ports.in.usecase;

import org.n3gd0r.crm.crmsecurity.application.domain.model.AuthenticatedUser;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.LoginRequest;

public interface MatchUserUseCase {
    AuthenticatedUser match(LoginRequest request);
}
