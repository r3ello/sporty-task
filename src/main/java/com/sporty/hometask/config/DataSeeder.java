package com.sporty.hometask.config;

import com.sporty.hometask.domain.ContributionConfig;
import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.RewardConfig;
import com.sporty.hometask.repository.JackpotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the jackpots defined in {@link JackpotProperties} (configured in
 * application.yaml) so both contribution/reward configurations can be exercised
 * out of the box. No-op if the database already has jackpots.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final JackpotRepository jackpotRepository;
    private final JackpotProperties properties;

    @Override
    public void run(String... args) {
        if (jackpotRepository.count() > 0) {
            return;
        }

        List<Jackpot> jackpots = properties.seed().stream()
                .map(DataSeeder::toJackpot)
                .toList();

        jackpotRepository.saveAll(jackpots);
        log.info("Seeded jackpots: {}", jackpots.stream().map(Jackpot::getCode).toList());
    }

    private static Jackpot toJackpot(JackpotProperties.Definition def) {
        return Jackpot.builder()
                .code(def.code())
                .initialPool(def.initialPool())
                .currentPool(def.initialPool())
                .contributionConfig(ContributionConfig.builder()
                        .type(def.contribution().type())
                        .percentage(def.contribution().percentage())
                        .minPercentage(def.contribution().minPercentage())
                        .decreaseRate(def.contribution().decreaseRate())
                        .build())
                .rewardConfig(RewardConfig.builder()
                        .type(def.reward().type())
                        .chance(def.reward().chance())
                        .initialChance(def.reward().initialChance())
                        .increaseRate(def.reward().increaseRate())
                        .poolLimit(def.reward().poolLimit())
                        .build())
                .build();
    }
}
