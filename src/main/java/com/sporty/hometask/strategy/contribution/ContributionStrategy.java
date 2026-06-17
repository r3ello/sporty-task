package com.sporty.hometask.strategy.contribution;

import com.sporty.hometask.domain.ContributionType;
import com.sporty.hometask.domain.Jackpot;

import java.math.BigDecimal;

/**
 * Computes how much a bet contributes to a jackpot pool.
 * <p>
 * Each implementation is a Spring bean that declares the {@link ContributionType}
 * it handles. Supporting a new contribution model is purely additive: add a new
 * enum value and a new bean - no existing code changes (Open/Closed).
 */
public interface ContributionStrategy {

    ContributionType type();

    /**
     * @param betAmount the stake placed
     * @param jackpot   the matched jackpot (its current pool may influence the result)
     * @return the amount to add to the jackpot pool
     */
    BigDecimal contribution(BigDecimal betAmount, Jackpot jackpot);
}
