package com.sporty.hometask.domain;

import com.sporty.hometask.strategy.contribution.ContributionStrategy;

/**
 * Identifies how a jackpot computes its contribution from a bet.
 * Adding a new strategy means adding a value here and a matching
 * {@link ContributionStrategy} bean.
 */
public enum ContributionType {
    FIXED,
    VARIABLE
}
