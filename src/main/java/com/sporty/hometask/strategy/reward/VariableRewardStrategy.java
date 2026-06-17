package com.sporty.hometask.strategy.reward;

import com.sporty.hometask.domain.Jackpot;
import com.sporty.hometask.domain.RewardConfig;
import com.sporty.hometask.domain.RewardType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Win chance that grows as the pool grows:
 * {@code chance = min(100, initialChance + increaseRate * currentPool)}.
 * Once the pool reaches the configured limit, the chance is 100%.
 */
@Component
public class VariableRewardStrategy implements RewardStrategy {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public RewardType type() {
        return RewardType.VARIABLE;
    }

    @Override
    public BigDecimal winProbability(Jackpot jackpot) {
        RewardConfig config = jackpot.getRewardConfig();
        BigDecimal pool = jackpot.getCurrentPool();

        if (config.getPoolLimit() != null && pool.compareTo(config.getPoolLimit()) >= 0) {
            return HUNDRED;
        }

        BigDecimal growth = config.getIncreaseRate().multiply(pool);
        return config.getInitialChance().add(growth).min(HUNDRED);
    }
}
