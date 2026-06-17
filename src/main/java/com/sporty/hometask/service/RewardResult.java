package com.sporty.hometask.service;

import java.math.BigDecimal;

/** Outcome of a reward evaluation. {@code rewardAmount} is null when not won. */
public record RewardResult(
        String betId,
        String jackpotId,
        boolean won,
        BigDecimal rewardAmount) {

    public static RewardResult won(String betId, String jackpotId, BigDecimal rewardAmount) {
        return new RewardResult(betId, jackpotId, true, rewardAmount);
    }

    public static RewardResult notWon(String betId, String jackpotId) {
        return new RewardResult(betId, jackpotId, false, null);
    }
}
