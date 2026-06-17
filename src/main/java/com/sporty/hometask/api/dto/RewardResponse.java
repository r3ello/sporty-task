package com.sporty.hometask.api.dto;

import com.sporty.hometask.service.RewardResult;

import java.math.BigDecimal;

/** Response for a reward evaluation. */
public record RewardResponse(
        String betId,
        String jackpotId,
        boolean won,
        BigDecimal rewardAmount,
        String message) {

    public static RewardResponse from(RewardResult result) {
        String message = result.won()
                ? "Congratulations! The bet won the jackpot."
                : "No jackpot reward for this bet.";
        return new RewardResponse(
                result.betId(),
                result.jackpotId(),
                result.won(),
                result.rewardAmount(),
                message);
    }
}
