package com.sporty.hometask.domain.strategy;

import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.RewardConfig;
import com.sporty.hometask.domain.RewardType;
import com.sporty.hometask.strategy.reward.FixedRewardStrategy;
import com.sporty.hometask.strategy.reward.VariableRewardStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RewardStrategyTest {

    private final FixedRewardStrategy fixed = new FixedRewardStrategy();
    private final VariableRewardStrategy variable = new VariableRewardStrategy();

    @Test
    void fixedChanceIsConstant() {
        Jackpot jackpot = jackpotWithPool(new BigDecimal("999"), RewardConfig.builder()
                .type(RewardType.FIXED)
                .chance(new BigDecimal("10"))
                .build());

        assertThat(fixed.winProbability(jackpot)).isEqualByComparingTo("10");
    }

    @Test
    void variableChanceGrowsWithPool() {
        // chance = 1 + 0.001 * 5000 = 6%
        Jackpot jackpot = jackpotWithPool(new BigDecimal("5000"), variableConfig(new BigDecimal("20000")));

        assertThat(variable.winProbability(jackpot)).isEqualByComparingTo("6.000");
    }

    @Test
    void variableChanceIsGuaranteedAtPoolLimit() {
        Jackpot jackpot = jackpotWithPool(new BigDecimal("20000"), variableConfig(new BigDecimal("20000")));

        assertThat(variable.winProbability(jackpot)).isEqualByComparingTo("100");
    }

    @Test
    void variableChanceIsCappedAt100EvenWithoutLimit() {
        Jackpot jackpot = jackpotWithPool(new BigDecimal("100000"), variableConfig(null));

        assertThat(variable.winProbability(jackpot)).isEqualByComparingTo("100");
    }

    private RewardConfig variableConfig(BigDecimal poolLimit) {
        return RewardConfig.builder()
                .type(RewardType.VARIABLE)
                .initialChance(new BigDecimal("1"))
                .increaseRate(new BigDecimal("0.001"))
                .poolLimit(poolLimit)
                .build();
    }

    private Jackpot jackpotWithPool(BigDecimal pool, RewardConfig config) {
        return Jackpot.builder()
                .code("j")
                .initialPool(pool)
                .currentPool(pool)
                .rewardConfig(config)
                .build();
    }
}
