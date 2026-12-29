package org.n3gd0r.crm.crmsecurity.adapters.in.web.response;

public record AuthenticatedResponse(String token, String tokenType, long expiresIn) {
}
