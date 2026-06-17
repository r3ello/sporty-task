package com.sporty.hometask.strategy.reward;

import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.RewardType;

import java.math.BigDecimal;

/**
 * Computes the probability (0-100) that a bet wins the jackpot reward.
 * <p>
 * Keeping this pure (probability in, no randomness) makes the math fully
 * testable; the actual win/lose draw lives in the service layer. Supporting a
 * new reward model is additive: a new {@link RewardType} value plus a new bean.
 */
public interface RewardStrategy {

    RewardType type();

    /**
     * @param jackpot the matched jackpot (its current pool may influence the chance)
     * @return win probability as a percentage in the range [0, 100]
     */
    BigDecimal winProbability(Jackpot jackpot);
}
