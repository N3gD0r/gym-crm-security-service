package org.n3gd0r.crm.crmsecurity.application.ports.out;

import org.n3gd0r.crm.crmsecurity.application.ports.in.command.ChangePasswordCommand;

public interface UserCredentialsPort {
    ChangePasswordResponse changePassword(ChangePasswordCommand command);
}
