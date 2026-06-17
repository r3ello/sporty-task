package com.sporty.hometask.strategy.contribution;

import com.sporty.hometask.domain.ContributionConfig;
import com.sporty.hometask.domain.ContributionType;
import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.Money;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Contributes a percentage that starts high and decreases linearly as the pool
 * grows: {@code pct = max(minPercentage, percentage - decreaseRate * currentPool)}.
 */
@Component
public class VariableContributionStrategy implements ContributionStrategy {

    @Override
    public ContributionType type() {
        return ContributionType.VARIABLE;
    }

    @Override
    public BigDecimal contribution(BigDecimal betAmount, Jackpot jackpot) {
        ContributionConfig config = jackpot.getContributionConfig();

        BigDecimal floor = config.getMinPercentage() != null
                ? config.getMinPercentage()
                : BigDecimal.ZERO;
        BigDecimal reduction = config.getDecreaseRate().multiply(jackpot.getCurrentPool());
        BigDecimal effectivePercentage = config.getPercentage().subtract(reduction).max(floor);

        return Money.percentageOf(betAmount, effectivePercentage);
    }
}
