package org.n3gd0r.crm.crmsecurity.adapters.in.web.controllers;

import jakarta.validation.Valid;
import jakarta.ws.rs.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.n3gd0r.crm.crmsecurity.adapters.in.web.request.TokenValidationRequest;
import org.n3gd0r.crm.crmsecurity.adapters.in.web.response.AuthenticatedResponse;
import org.n3gd0r.crm.crmsecurity.adapters.in.web.response.TokenValidationResponse;
import org.n3gd0r.crm.crmsecurity.application.domain.JwtTokenService;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.ChangePasswordCommand;
import org.n3gd0r.crm.crmsecurity.application.ports.in.command.LoginRequest;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.ChangePasswordUseCase;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.LogoutUseCase;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.MatchUserUseCase;
import org.n3gd0r.crm.crmsecurity.application.ports.in.usecase.TokenValidationUseCase;
import org.n3gd0r.crm.crmsecurity.infrastructure.config.JwtProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v{version}/users", version = "1")
public class AuthenticationController {
    private final MatchUserUseCase matchUserUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final JwtTokenService jwtTokenService;
    private final JwtProperties jwtProperties;
    private final LogoutUseCase logoutUseCase;
    private final TokenValidationUseCase tokenValidationUseCase;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request) {
        var user = matchUserUseCase.match(request);
        var jwt = jwtTokenService.issue(user);
        long expiresIn = Math.max(Duration.between(Instant.now(), jwt.getExpiresAt()).toSeconds(), 0);
        return ResponseEntity.ok(new AuthenticatedResponse(jwt.getTokenValue(), "Bearer", expiresIn));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@AuthenticationPrincipal JwtAuthenticationToken principal) {
        var token = principal.getToken();
        String role = token.hasClaim(jwtProperties.role()) ? String.valueOf(token.getClaim(jwtProperties.role())) : null;
        logoutUseCase.logout(token.getId(), token.getSubject(), role, token.getExpiresAt());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password")
    public ResponseEntity<?> changeLogin(@AuthenticationPrincipal JwtAuthenticationToken principal, @RequestBody @Valid ChangePasswordCommand request) {
        if (principal == null || !principal.getName().equals(request.username())) {
            throw new ForbiddenException("Can only change own password");
        }
        changePasswordUseCase.changePassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/token/validate")
    public ResponseEntity<?> validate(@RequestBody @Valid TokenValidationRequest request) {
        var result = tokenValidationUseCase.validate(request.token());
        return result.valid()
                ? ResponseEntity.ok(new TokenValidationResponse(true, result.subject(), result.role(), result.expiresAt(), null))
                : ResponseEntity.status(401).body(new TokenValidationResponse(false, null, null, null, result.reason()));
    }
}
