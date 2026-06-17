package com.sporty.hometask.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Per-jackpot reward configuration. The meaning of the numeric fields depends
 * on {@link #type}:
 * <ul>
 *   <li>FIXED    - {@code chance} is the flat win chance percentage.</li>
 *   <li>VARIABLE - {@code initialChance} grows by {@code increaseRate} per unit
 *       of pool; once the pool reaches {@code poolLimit} the chance is 100%.</li>
 * </ul>
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RewardConfig {

    @Enumerated(EnumType.STRING)
    @Column(name = "reward_type", nullable = false)
    private RewardType type;

    @Column(name = "reward_chance", precision = 10, scale = 4)
    private BigDecimal chance;

    @Column(name = "reward_initial_chance", precision = 10, scale = 4)
    private BigDecimal initialChance;

    // Small per-unit rate (e.g. 0.001) - needs a high scale or it rounds to zero.
    @Column(name = "reward_increase_rate", precision = 19, scale = 10)
    private BigDecimal increaseRate;

    @Column(name = "reward_pool_limit", precision = 19, scale = 4)
    private BigDecimal poolLimit;
}
