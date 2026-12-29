package org.n3gd0r.crm.crmsecurity.application.ports.in.usecase;

import org.n3gd0r.crm.crmsecurity.application.ports.in.command.ChangePasswordCommand;

public interface ChangePasswordUseCase {
    void changePassword(ChangePasswordCommand command);
}
