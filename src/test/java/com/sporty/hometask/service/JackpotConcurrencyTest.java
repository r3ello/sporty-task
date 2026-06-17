package com.sporty.hometask.service;

import com.sporty.hometask.domain.ContributionConfig;
import com.sporty.hometask.domain.ContributionType;
import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.RewardConfig;
import com.sporty.hometask.domain.RewardType;
import com.sporty.hometask.messaging.BetMessage;
import com.sporty.hometask.repository.JackpotRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves the second race condition is handled: many <em>different</em> bets
 * contributing to the <em>same</em> jackpot concurrently must not lose updates.
 * Without optimistic locking + retry the final pool would be less than the sum of
 * contributions.
 */
@SpringBootTest
class JackpotConcurrencyTest {

    @Autowired
    private JackpotOperations jackpotOperations;

    @Autowired
    private JackpotRepository jackpotRepository;

    @Test
    void concurrentContributionsToSameJackpotAreNotLost() throws Exception {
        String code = "jp-concurrency-" + UUID.randomUUID();
        jackpotRepository.saveAndFlush(Jackpot.builder()
                .code(code)
                .initialPool(new BigDecimal("0.00"))
                .currentPool(new BigDecimal("0.00"))
                .contributionConfig(ContributionConfig.builder()
                        .type(ContributionType.FIXED)
                        .percentage(new BigDecimal("10")) // 10% of every stake
                        .build())
                .rewardConfig(RewardConfig.builder()
                        .type(RewardType.FIXED)
                        .chance(BigDecimal.ZERO)
                        .build())
                .build());

        int threads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            int n = i;
            futures.add(executor.submit(() -> {
                ready.await(); // release all threads at once to maximise contention
                return jackpotOperations.contribute(
                        new BetMessage("cbet-" + n, "user-1", code, new BigDecimal("100")));
            }));
        }
        ready.countDown();
        for (Future<?> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        executor.shutdown();

        // 10 bets x (10% of 100 = 10.00) = 100.00, none lost.
        assertThat(jackpotRepository.findByCode(code).orElseThrow().getCurrentPool())
                .isEqualByComparingTo("100.00");
    }
}
