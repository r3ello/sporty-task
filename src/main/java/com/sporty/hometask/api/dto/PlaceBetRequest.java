package com.sporty.hometask.api.dto;

import com.sporty.hometask.messaging.BetMessage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Request body for publishing a bet. */
public record PlaceBetRequest(
        @NotBlank String betId,
        @NotBlank String userId,
        @NotBlank String jackpotId,
        @NotNull @Positive BigDecimal amount) {

    public BetMessage toMessage() {
        return new BetMessage(betId, userId, jackpotId, amount);
    }
}
