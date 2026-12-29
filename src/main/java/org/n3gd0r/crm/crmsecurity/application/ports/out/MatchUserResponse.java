package org.n3gd0r.crm.crmsecurity.application.ports.out;

public record MatchUserResponse(boolean authenticated, String username, String role) {
    public static MatchUserResponse ok(String username, String role) {
        return new MatchUserResponse(true, username, role);
    }

    public static MatchUserResponse denied() {
        return new MatchUserResponse(false, null, null);
    }
}
