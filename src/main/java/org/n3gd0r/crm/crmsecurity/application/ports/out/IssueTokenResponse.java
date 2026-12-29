package org.n3gd0r.crm.crmsecurity.application.ports.out;

public record IssueTokenResponse(String token, String tokenType, long expiresIn) {
    public static IssueTokenResponse denied() {
        return new IssueTokenResponse(null, null, 0);
    }
}
