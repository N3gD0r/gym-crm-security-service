package org.n3gd0r.crm.crmsecurity.application.ports.in.command;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String username, @NotBlank String password) {
}
