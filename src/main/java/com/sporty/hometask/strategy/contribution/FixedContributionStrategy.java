package com.sporty.hometask.strategy.contribution;

import com.sporty.hometask.domain.ContributionType;
import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.Money;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Contributes a flat percentage of the bet amount, independent of pool size. */
@Component
public class FixedContributionStrategy implements ContributionStrategy {

    @Override
    public ContributionType type() {
        return ContributionType.FIXED;
    }

    @Override
    public BigDecimal contribution(BigDecimal betAmount, Jackpot jackpot) {
        BigDecimal percentage = jackpot.getContributionConfig().getPercentage();
        return Money.percentageOf(betAmount, percentage);
    }
}
