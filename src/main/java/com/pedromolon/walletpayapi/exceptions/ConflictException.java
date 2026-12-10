package com.pedromolon.walletpayapi.exceptions;

import org.springframework.http.HttpStatus;

public class ConflictException extends BusinessException {
    public ConflictException(String code, String message) {
        super(HttpStatus.CONFLICT, code, message);
    }
}
