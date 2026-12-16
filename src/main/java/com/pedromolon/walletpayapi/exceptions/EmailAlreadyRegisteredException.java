package com.pedromolon.walletpayapi.exceptions;

import org.springframework.http.HttpStatus;

public class EmailAlreadyRegisteredException extends BusinessException {
    public EmailAlreadyRegisteredException() {
        super(HttpStatus.CONFLICT, "EMAIL_ALREADY_REGISTERED", "E-mail já registrado");
    }
}
