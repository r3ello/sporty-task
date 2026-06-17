package com.sporty.hometask.messaging;

import com.sporty.hometask.service.JackpotOperations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BetEventConsumer {

    private final JackpotOperations jackpotOperations;

    @EventListener
    public void on(BetReceivedEvent event) {
        BetMessage bet = event.bet();
        log.info("Consumed bet from topic '{}': {}", Topics.JACKPOT_BETS, bet);
        try {
            jackpotOperations.contribute(bet);
        } catch (DataIntegrityViolationException duplicate) {
            // Two deliveries of the same bet raced past the existence pre-check;
            // the unique betId constraint rejected the second. Idempotent no-op.
            log.warn("Bet '{}' already processed (duplicate delivery) - skipping", bet.betId());
        }
    }
}
