package com.sporty.hometask.messaging;

/**
 * Internal application event standing in for a Kafka record on the
 * {@code jackpot-bets} topic. Lets the mock publisher hand off to the consumer
 * without a direct method call, preserving producer/consumer decoupling.
 */
public record BetReceivedEvent(BetMessage bet) {
}
