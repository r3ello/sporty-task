package com.sporty.hometask.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/** Record of a single bet's contribution to a jackpot pool. */
@Entity
@Table(name = "jackpot_contribution")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JackpotContribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String betId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String jackpotId;

    /** The bet amount that produced this contribution. */
    @Column(nullable = false,precision = 10, scale = 4)
    private BigDecimal stakeAmount;

    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal contributionAmount;

    /** Jackpot pool value right after this contribution was applied. */
    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal currentJackpotAmount;

    @Column(nullable = false)
    private Instant createdAt;
}
