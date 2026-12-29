package org.n3gd0r.crm.crmsecurity.application.ports.out;

public interface UserEventsPort {
    void loggedIn(String username, String role);
    void loggedOut(String username, String role);
    void passwordChanged(String username);
}
