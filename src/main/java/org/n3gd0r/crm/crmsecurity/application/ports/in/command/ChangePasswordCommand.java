package org.n3gd0r.crm.crmsecurity.application.ports.in.command;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordCommand(@NotBlank String username, @NotBlank String oldPassword, @NotBlank String newPassword) {
}
