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
 * Per-jackpot contribution configuration. The meaning of the numeric fields
 * depends on {@link #type}:
 * <ul>
 *   <li>FIXED    - {@code percentage} is the flat percentage of the bet amount.</li>
 *   <li>VARIABLE - {@code percentage} is the starting percentage; it decreases
 *       by {@code decreaseRate} per unit of pool, never falling below
 *       {@code minPercentage}.</li>
 * </ul>
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContributionConfig {

    @Enumerated(EnumType.STRING)
    @Column(name = "contribution_type", nullable = false)
    private ContributionType type;

    @Column(name = "contribution_percentage", precision = 9, scale = 4)
    private BigDecimal percentage;

    @Column(name = "contribution_min_percentage", precision = 9, scale = 4)
    private BigDecimal minPercentage;

    // Small per-unit rate (e.g. 0.0001) - needs a high scale or it rounds to zero.
    @Column(name = "contribution_decrease_rate", precision = 19, scale = 10)
    private BigDecimal decreaseRate;
}
