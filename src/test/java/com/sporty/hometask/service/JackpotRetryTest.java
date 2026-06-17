package com.sporty.hometask.service;

import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.messaging.BetMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies the optimistic-lock retry wiring: a transient
 * {@link ObjectOptimisticLockingFailureException} is retried (against a fresh
 * call) rather than propagated.
 */
@SpringBootTest
class JackpotRetryTest {

    @Autowired
    private JackpotOperations jackpotOperations;

    @MockitoBean
    private JackpotService jackpotService;

    @Test
    void retriesContributionOnOptimisticLockFailure() {
        BetMessage bet = new BetMessage("bet-1", "user-1", "jackpot-fixed", new BigDecimal("100"));
        when(jackpotService.contribute(eq(bet)))
                .thenThrow(new ObjectOptimisticLockingFailureException(Jackpot.class, 1L))
                .thenReturn(Optional.empty());

        jackpotOperations.contribute(bet);

        // first attempt threw the lock failure, second attempt succeeded
        verify(jackpotService, times(2)).contribute(eq(bet));
    }
}
