package com.sporty.hometask.service;

import com.sporty.hometask.domain.Bet;
import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.JackpotReward;
import com.sporty.hometask.domain.RewardConfig;
import com.sporty.hometask.domain.RewardType;
import com.sporty.hometask.exception.BetNotFoundException;
import com.sporty.hometask.strategy.contribution.ContributionStrategyResolver;
import com.sporty.hometask.strategy.contribution.FixedContributionStrategy;
import com.sporty.hometask.strategy.reward.FixedRewardStrategy;
import com.sporty.hometask.strategy.reward.RewardStrategyResolver;
import com.sporty.hometask.strategy.contribution.VariableContributionStrategy;
import com.sporty.hometask.strategy.reward.VariableRewardStrategy;
import com.sporty.hometask.repository.BetRepository;
import com.sporty.hometask.repository.JackpotContributionRepository;
import com.sporty.hometask.repository.JackpotRepository;
import com.sporty.hometask.repository.JackpotRewardRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleSupplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JackpotServiceTest {

    private final JackpotRepository jackpotRepository = mock(JackpotRepository.class);
    private final BetRepository betRepository = mock(BetRepository.class);
    private final JackpotContributionRepository contributionRepository = mock(JackpotContributionRepository.class);
    private final JackpotRewardRepository rewardRepository = mock(JackpotRewardRepository.class);

    private final ContributionStrategyResolver contributionResolver = new ContributionStrategyResolver(
            List.of(new FixedContributionStrategy(), new VariableContributionStrategy()));
    private final RewardStrategyResolver rewardResolver = new RewardStrategyResolver(
            List.of(new FixedRewardStrategy(), new VariableRewardStrategy()));

    @Test
    void winningBetReceivesPoolAndResetsJackpot() {
        Jackpot jackpot = fixedChanceJackpot(); // initial 1000, current 1500, chance 10%
        Bet bet = bet("bet-1", "jackpot-fixed");
        when(betRepository.findByBetId("bet-1")).thenReturn(Optional.of(bet));
        when(jackpotRepository.findByCode("jackpot-fixed")).thenReturn(Optional.of(jackpot));
        when(rewardRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // draw 0.0 is always below any positive chance -> guaranteed win
        JackpotService service = serviceWithDraw(() -> 0.0);
        RewardResult result = service.evaluateReward("bet-1");

        assertThat(result.won()).isTrue();
        assertThat(result.rewardAmount()).isEqualByComparingTo("1500.00");
        assertThat(jackpot.getCurrentPool()).isEqualByComparingTo("1000.00"); // reset to initial
        verify(rewardRepository).save(any(JackpotReward.class));
        verify(jackpotRepository).save(jackpot);
    }

    @Test
    void losingBetLeavesPoolUntouched() {
        Jackpot jackpot = fixedChanceJackpot();
        Bet bet = bet("bet-1", "jackpot-fixed");
        when(betRepository.findByBetId("bet-1")).thenReturn(Optional.of(bet));
        when(jackpotRepository.findByCode("jackpot-fixed")).thenReturn(Optional.of(jackpot));

        // draw 99.99 is above the 10% chance -> loss
        JackpotService service = serviceWithDraw(() -> 99.99);
        RewardResult result = service.evaluateReward("bet-1");

        assertThat(result.won()).isFalse();
        assertThat(result.rewardAmount()).isNull();
        assertThat(jackpot.getCurrentPool()).isEqualByComparingTo("1500.00"); // unchanged
        verify(rewardRepository, never()).save(any());
    }

    @Test
    void evaluatingUnknownBetFails() {
        when(betRepository.findByBetId("missing")).thenReturn(Optional.empty());

        JackpotService service = serviceWithDraw(() -> 0.0);

        assertThatThrownBy(() -> service.evaluateReward("missing"))
                .isInstanceOf(BetNotFoundException.class);
    }

    private JackpotService serviceWithDraw(DoubleSupplier draw) {
        return new JackpotService(jackpotRepository, betRepository, contributionRepository,
                rewardRepository, contributionResolver, rewardResolver, draw);
    }

    private Jackpot fixedChanceJackpot() {
        return Jackpot.builder()
                .code("jackpot-fixed")
                .initialPool(new BigDecimal("1000.00"))
                .currentPool(new BigDecimal("1500.00"))
                .rewardConfig(RewardConfig.builder()
                        .type(RewardType.FIXED)
                        .chance(new BigDecimal("10"))
                        .build())
                .build();
    }

    private Bet bet(String betId, String jackpotId) {
        return Bet.builder()
                .betId(betId)
                .userId("user-1")
                .jackpotId(jackpotId)
                .amount(new BigDecimal("100"))
                .build();
    }
}
