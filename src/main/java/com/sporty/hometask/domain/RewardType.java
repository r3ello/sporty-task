package com.sporty.hometask.domain;

import com.sporty.hometask.strategy.reward.RewardStrategy;

/**
 * Identifies how a jackpot computes the chance of winning a reward.
 * Adding a new strategy means adding a value here and a matching
 * {@link RewardStrategy} bean.
 */
public enum RewardType {
    FIXED,
    VARIABLE
}
