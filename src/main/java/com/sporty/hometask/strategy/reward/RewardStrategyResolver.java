package com.sporty.hometask.strategy.reward;

import com.sporty.hometask.domain.RewardType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves the {@link RewardStrategy} for a given {@link RewardType}.
 * Spring injects every strategy bean, so newly added strategies are picked up
 * automatically.
 */
@Component
public class RewardStrategyResolver {

    private final Map<RewardType, RewardStrategy> strategies =
            new EnumMap<>(RewardType.class);

    public RewardStrategyResolver(List<RewardStrategy> strategies) {
        strategies.forEach(strategy -> this.strategies.put(strategy.type(), strategy));
    }

    public RewardStrategy resolve(RewardType type) {
        RewardStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalStateException("No reward strategy registered for type " + type);
        }
        return strategy;
    }
}
