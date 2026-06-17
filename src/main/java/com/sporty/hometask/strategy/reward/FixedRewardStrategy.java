package com.sporty.hometask.strategy.reward;

import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.RewardType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Flat win chance, independent of pool size. */
@Component
public class FixedRewardStrategy implements RewardStrategy {

    @Override
    public RewardType type() {
        return RewardType.FIXED;
    }

    @Override
    public BigDecimal winProbability(Jackpot jackpot) {
        return jackpot.getRewardConfig().getChance();
    }
}
