package com.sporty.hometask.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * A jackpot pool plus its (pluggable) contribution and reward configuration.
 * The current pool is mutated through {@link #addContribution(BigDecimal)} and
 * {@link #resetPool()}; the {@code @Version} field guards concurrent updates.
 */
@Entity
@Table(name = "jackpot")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Jackpot {

    /** Internal surrogate primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private BigDecimal initialPool;

    @Column(nullable = false)
    private BigDecimal currentPool;

    @Version
    private Long version;

    @Embedded
    private ContributionConfig contributionConfig;

    @Embedded
    private RewardConfig rewardConfig;

    public void addContribution(BigDecimal amount) {
        this.currentPool = Money.scaled(this.currentPool.add(amount));
    }

    /** Resets the pool back to its configured initial value (after a win). */
    public void resetPool() {
        this.currentPool = this.initialPool;
    }
}
