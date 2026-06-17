package com.sporty.hometask.service;

import com.sporty.hometask.messaging.BetEventPublisher;
import com.sporty.hometask.messaging.BetMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Entry point for use case (1): publishing a bet to the topic. */
@Service
@RequiredArgsConstructor
public class BetService {

    private final BetEventPublisher publisher;

    public void publish(BetMessage bet) {
        publisher.publish(bet);
    }
}
