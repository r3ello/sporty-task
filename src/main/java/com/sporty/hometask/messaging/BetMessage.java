package com.sporty.hometask.messaging;

import java.math.BigDecimal;

/**
 * The bet payload exchanged over the {@code jackpot-bets} topic. Kept separate
 * from the {@code Bet} JPA entity so the wire contract and the persistence model
 * can evolve independently.
 */
public record BetMessage(
        String betId,
        String userId,
        String jackpotId,
        BigDecimal amount) {
}
