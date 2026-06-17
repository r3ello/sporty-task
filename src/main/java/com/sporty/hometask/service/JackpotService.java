package com.sporty.hometask.service;

import com.sporty.hometask.domain.Bet;
import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.JackpotContribution;
import com.sporty.hometask.domain.JackpotReward;
import com.sporty.hometask.exception.BetNotFoundException;
import com.sporty.hometask.strategy.contribution.ContributionStrategyResolver;
import com.sporty.hometask.strategy.reward.RewardStrategyResolver;
import com.sporty.hometask.messaging.BetMessage;
import com.sporty.hometask.repository.BetRepository;
import com.sporty.hometask.repository.JackpotContributionRepository;
import com.sporty.hometask.repository.JackpotRepository;
import com.sporty.hometask.repository.JackpotRewardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.function.DoubleSupplier;

/**
 * Core domain service: contributes consumed bets to their jackpot (use case 3)
 * and evaluates whether a bet wins a reward (use case 4).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JackpotService {

    private final JackpotRepository jackpotRepository;
    private final BetRepository betRepository;
    private final JackpotContributionRepository contributionRepository;
    private final JackpotRewardRepository rewardRepository;
    private final ContributionStrategyResolver contributionStrategyResolver;
    private final RewardStrategyResolver rewardStrategyResolver;
    private final DoubleSupplier rewardDraw;

    /**
     * Applies a bet to its matching jackpot pool. No-op (logged) if there is no
     * jackpot for the bet's jackpot id, or if the bet was already processed.
     */
    @Transactional
    public Optional<JackpotContribution> contribute(BetMessage bet) {
        Optional<Jackpot> match = jackpotRepository.findByCode(bet.jackpotId());
        if (match.isEmpty()) {
            log.warn("No jackpot '{}' for bet '{}' - skipping contribution", bet.jackpotId(), bet.betId());
            return Optional.empty();
        }
        if (betRepository.existsByBetId(bet.betId())) {
            log.warn("Bet '{}' already processed - skipping duplicate", bet.betId());
            return Optional.empty();
        }

        Jackpot jackpot = match.get();
        // Fail fast on the concurrent-duplicate race: the unique constraint on betId
        // is the real guard. saveAndFlush surfaces the violation here (before touching
        // the pool); the consumer catches it and treats the bet as already processed.
        betRepository.saveAndFlush(toEntity(bet));

        BigDecimal contributionAmount = contributionStrategyResolver
                .resolve(jackpot.getContributionConfig().getType())
                .contribution(bet.amount(), jackpot);

        jackpot.addContribution(contributionAmount);
        jackpotRepository.save(jackpot);

        JackpotContribution contribution = contributionRepository.save(JackpotContribution.builder()
                .betId(bet.betId())
                .userId(bet.userId())
                .jackpotId(jackpot.getCode())
                .stakeAmount(bet.amount())
                .contributionAmount(contributionAmount)
                .currentJackpotAmount(jackpot.getCurrentPool())
                .createdAt(Instant.now())
                .build());

        log.info("Bet '{}' contributed {} to jackpot '{}' (pool now {})",
                bet.betId(), contributionAmount, jackpot.getCode(), jackpot.getCurrentPool());
        return Optional.of(contribution);
    }

    /**
     * Evaluates whether the given bet wins the jackpot reward. On a win, records
     * the reward (the whole current pool) and resets the pool to its initial value.
     */
    @Transactional
    public RewardResult evaluateReward(String betId) {
        Bet bet = betRepository.findByBetId(betId)
                .orElseThrow(() -> new BetNotFoundException(betId));
        Jackpot jackpot = jackpotRepository.findByCode(bet.getJackpotId())
                .orElseThrow(() -> new IllegalStateException(
                        "Jackpot '" + bet.getJackpotId() + "' for bet '" + betId + "' no longer exists"));

        BigDecimal winProbability = rewardStrategyResolver
                .resolve(jackpot.getRewardConfig().getType())
                .winProbability(jackpot);

        boolean won = rewardDraw.getAsDouble() < winProbability.doubleValue();
        if (!won) {
            log.info("Bet '{}' did not win jackpot '{}' (chance was {}%)",
                    betId, jackpot.getCode(), winProbability);
            return RewardResult.notWon(betId, jackpot.getCode());
        }

        BigDecimal rewardAmount = jackpot.getCurrentPool();
        rewardRepository.save(JackpotReward.builder()
                .betId(betId)
                .userId(bet.getUserId())
                .jackpotId(jackpot.getCode())
                .rewardAmount(rewardAmount)
                .createdAt(Instant.now())
                .build());

        jackpot.resetPool();
        jackpotRepository.save(jackpot);

        log.info("Bet '{}' WON {} from jackpot '{}' - pool reset to {}",
                betId, rewardAmount, jackpot.getCode(), jackpot.getInitialPool());
        return RewardResult.won(betId, jackpot.getCode(), rewardAmount);
    }

    private Bet toEntity(BetMessage bet) {
        return Bet.builder()
                .betId(bet.betId())
                .userId(bet.userId())
                .jackpotId(bet.jackpotId())
                .amount(bet.amount())
                .build();
    }
}
