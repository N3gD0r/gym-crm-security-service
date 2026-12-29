package org.n3gd0r.crm.crmsecurity.application.ports.out;

public record ChangePasswordResponse(boolean changed, String error) {
    public static ChangePasswordResponse ok() {
        return new ChangePasswordResponse(true, null);
    }

    public static ChangePasswordResponse failed(String error) {
        return new ChangePasswordResponse(false, error);
    }
}
