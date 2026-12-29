package org.n3gd0r.crm.crmsecurity.application.domain.exception;

public class PasswordChangeFailedException extends RuntimeException {
    public PasswordChangeFailedException(String error) {
        super(error == null ? "Password change rejected" : error);
    }
}
