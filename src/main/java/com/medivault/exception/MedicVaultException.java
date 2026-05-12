package com.medivault.exception;

public class MedicVaultException extends RuntimeException {
    public MedicVaultException(String message) {
        super(message);
    }

    public MedicVaultException(String message, Throwable cause) {
        super(message, cause);
    }
}
