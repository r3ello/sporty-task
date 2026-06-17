package com.sporty.hometask.config;

import com.sporty.hometask.domain.ContributionType;
import com.sporty.hometask.domain.RewardType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

/**
 * Operator-tunable jackpot definitions, bound from {@code jackpot.seed} in
 * application.yaml. Keeping these as external configuration (rather than literals
 * in code) is deliberate: in production they come from product/actuarial tuning,
 * so they should be changeable without recompiling.
 */
@Validated
@ConfigurationProperties(prefix = "jackpot")
public record JackpotProperties(@Valid @NotEmpty List<Definition> seed) {

    public record Definition(
            @NotBlank String code,
            @NotNull @Positive BigDecimal initialPool,
            @Valid @NotNull Contribution contribution,
            @Valid @NotNull Reward reward) {
    }

    /** FIXED uses {@code percentage}; VARIABLE uses all three. */
    public record Contribution(
            @NotNull ContributionType type,
            BigDecimal percentage,
            BigDecimal minPercentage,
            BigDecimal decreaseRate) {
    }

    /** FIXED uses {@code chance}; VARIABLE uses the remaining three. */
    public record Reward(
            @NotNull RewardType type,
            BigDecimal chance,
            BigDecimal initialChance,
            BigDecimal increaseRate,
            BigDecimal poolLimit) {
    }
}
