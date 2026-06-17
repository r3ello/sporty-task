package com.sporty.hometask.service;

import com.sporty.hometask.domain.JackpotContribution;
import com.sporty.hometask.messaging.BetMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Public entry point for the jackpot use cases. It wraps the transactional
 * {@link JackpotService} with optimistic-lock retry.
 * <p>
 * The jackpot pool is updated by two competing writers: contributions (from the
 * consumer) and reward resets (from the API). The {@code @Version} field on
 * {@code Jackpot} makes the loser of a concurrent update fail with
 * {@link OptimisticLockingFailureException}; here we simply re-run the operation.
 * Because each call to {@code JackpotService} re-reads the jackpot in a fresh
 * transaction, the retry naturally recomputes against the committed pool — which
 * matters for the VARIABLE strategy, whose amount depends on the current pool.
 * <p>
 * Retry must wrap a <em>fresh</em> transaction per attempt, hence this sits in a
 * separate bean from the {@code @Transactional} methods it calls.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JackpotOperations {

    private final JackpotService jackpotService;

    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 50, maxDelay = 1000, multiplier = 2.0, random = true))
    public Optional<JackpotContribution> contribute(BetMessage bet) {
        return jackpotService.contribute(bet);
    }

    @Retryable(
            retryFor = OptimisticLockingFailureException.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 50, maxDelay = 1000, multiplier = 2.0, random = true))
    public RewardResult evaluateReward(String betId) {
        return jackpotService.evaluateReward(betId);
    }

    /**
     * Contribution retries exhausted under sustained contention: give up without
     * losing the bet silently. This is where a dead-letter / metric would hook in.
     */
    @Recover
    public Optional<JackpotContribution> contributionExhausted(OptimisticLockingFailureException e, BetMessage bet) {
        log.error("Bet '{}' could not contribute to jackpot '{}' after retries (contention) - needs dead-letter handling",
                bet.betId(), bet.jackpotId(), e);
        return Optional.empty();
    }
}
