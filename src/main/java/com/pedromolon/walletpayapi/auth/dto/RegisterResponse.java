package com.pedromolon.walletpayapi.auth.dto;

import java.time.Instant;
import java.util.UUID;

public record RegisterResponse(
        UUID id,
        String name,
        String email,
        UUID walletId,
        Instant createdAt
) {
}
