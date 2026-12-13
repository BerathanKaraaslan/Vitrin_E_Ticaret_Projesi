package com.ekip.eticaret.exception;

/** Kullanıcıya güvenle gösterilebilen iş kuralı/doğrulama hatası. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
