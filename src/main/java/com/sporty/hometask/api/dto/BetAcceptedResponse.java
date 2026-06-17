package com.sporty.hometask.api.dto;

/** Acknowledgement that a bet was accepted and published to the topic. */
public record BetAcceptedResponse(String betId, String status) {

    public static BetAcceptedResponse published(String betId) {
        return new BetAcceptedResponse(betId, "PUBLISHED");
    }
}
