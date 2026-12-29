package org.n3gd0r.crm.crmsecurity.application.ports.in.usecase;

import org.n3gd0r.crm.crmsecurity.application.domain.model.ValidatedToken;

public interface TokenValidationUseCase {
    ValidatedToken validate(String rawToken);
}
