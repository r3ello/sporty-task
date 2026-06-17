package com.sporty.hometask.domain.strategy;

import com.sporty.hometask.domain.ContributionConfig;
import com.sporty.hometask.domain.ContributionType;
import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.strategy.contribution.FixedContributionStrategy;
import com.sporty.hometask.strategy.contribution.VariableContributionStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ContributionStrategyTest {

    private final FixedContributionStrategy fixed = new FixedContributionStrategy();
    private final VariableContributionStrategy variable = new VariableContributionStrategy();

    @Test
    void fixedContributionIsFlatPercentageOfStake() {
        Jackpot jackpot = jackpotWithPool(new BigDecimal("1000.00"), ContributionConfig.builder()
                .type(ContributionType.FIXED)
                .percentage(new BigDecimal("5"))
                .build());

        BigDecimal contribution = fixed.contribution(new BigDecimal("200"), jackpot);

        assertThat(contribution).isEqualByComparingTo("10.00");
    }

    @Test
    void variableContributionDecreasesAsPoolGrows() {
        // pct = 10 - 0.0001 * 5000 = 9.5%  ->  200 * 9.5% = 19.00
        Jackpot jackpot = jackpotWithPool(new BigDecimal("5000"), variableConfig());

        BigDecimal contribution = variable.contribution(new BigDecimal("200"), jackpot);

        assertThat(contribution).isEqualByComparingTo("19.00");
    }

    @Test
    void variableContributionNeverDropsBelowFloor() {
        // pct = 10 - 0.0001 * 200000 = -10 -> clamped to floor 1%  ->  200 * 1% = 2.00
        Jackpot jackpot = jackpotWithPool(new BigDecimal("200000"), variableConfig());

        BigDecimal contribution = variable.contribution(new BigDecimal("200"), jackpot);

        assertThat(contribution).isEqualByComparingTo("2.00");
    }

    private ContributionConfig variableConfig() {
        return ContributionConfig.builder()
                .type(ContributionType.VARIABLE)
                .percentage(new BigDecimal("10"))
                .minPercentage(new BigDecimal("1"))
                .decreaseRate(new BigDecimal("0.0001"))
                .build();
    }

    private Jackpot jackpotWithPool(BigDecimal pool, ContributionConfig config) {
        return Jackpot.builder()
                .code("j")
                .initialPool(pool)
                .currentPool(pool)
                .contributionConfig(config)
                .build();
    }
}
