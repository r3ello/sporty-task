package com.sporty.hometask.strategy.contribution;

import com.sporty.hometask.domain.ContributionType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves the {@link ContributionStrategy} for a given {@link ContributionType}.
 * Spring injects every strategy bean, so newly added strategies are picked up
 * automatically.
 */
@Component
public class ContributionStrategyResolver {

    private final Map<ContributionType, ContributionStrategy> strategies =
            new EnumMap<>(ContributionType.class);

    public ContributionStrategyResolver(List<ContributionStrategy> strategies) {
        strategies.forEach(strategy -> this.strategies.put(strategy.type(), strategy));
    }

    public ContributionStrategy resolve(ContributionType type) {
        ContributionStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalStateException("No contribution strategy registered for type " + type);
        }
        return strategy;
    }
}
