package com.sporty.hometask.repository;

import com.sporty.hometask.domain.ContributionConfig;
import com.sporty.hometask.domain.ContributionType;
import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.RewardConfig;
import com.sporty.hometask.domain.RewardType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards against the column scale regression where small per-unit rates
 * (e.g. 0.0001) were silently rounded to zero by the default DECIMAL mapping.
 */
@DataJpaTest
class JackpotPersistenceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JackpotRepository jackpotRepository;

    @Test
    void smallPerUnitRatesSurviveRoundTrip() {
        Jackpot jackpot = Jackpot.builder()
                .code("jackpot-variable")
                .initialPool(new BigDecimal("5000.00"))
                .currentPool(new BigDecimal("5000.00"))
                .contributionConfig(ContributionConfig.builder()
                        .type(ContributionType.VARIABLE)
                        .percentage(new BigDecimal("10"))
                        .minPercentage(new BigDecimal("1"))
                        .decreaseRate(new BigDecimal("0.0001"))
                        .build())
                .rewardConfig(RewardConfig.builder()
                        .type(RewardType.VARIABLE)
                        .initialChance(new BigDecimal("1"))
                        .increaseRate(new BigDecimal("0.001"))
                        .poolLimit(new BigDecimal("20000"))
                        .build())
                .build();

        jackpotRepository.save(jackpot);
        entityManager.flush();
        entityManager.clear();

        Jackpot reloaded = jackpotRepository.findByCode("jackpot-variable").orElseThrow();
        assertThat(reloaded.getContributionConfig().getDecreaseRate()).isEqualByComparingTo("0.0001");
        assertThat(reloaded.getRewardConfig().getIncreaseRate()).isEqualByComparingTo("0.001");
    }
}
