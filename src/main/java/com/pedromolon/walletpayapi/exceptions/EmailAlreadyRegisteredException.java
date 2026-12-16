package com.pedromolon.walletpayapi.exceptions;

import org.springframework.http.HttpStatus;

public class EmailAlreadyRegisteredException extends BusinessException {
    public EmailAlreadyRegisteredException() {
        super(HttpStatus.CONFLICT, "EMAIL_ALREDY_EXISTS", "E-mail já existente");
    }
}
