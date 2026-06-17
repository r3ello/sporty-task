package com.sporty.hometask.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MockBetEventPublisher implements BetEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void publish(BetMessage bet) {
        log.info("[{}] Publishing bet to topic '{}': {}", "MOCK-KAFKA", Topics.JACKPOT_BETS, bet);
        eventPublisher.publishEvent(new BetReceivedEvent(bet));
    }
}
