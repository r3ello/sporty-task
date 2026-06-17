package com.sporty.hometask.exception;

/** Raised when a reward is requested for a bet that has not been processed. */
public class BetNotFoundException extends RuntimeException {

    public BetNotFoundException(String betId) {
        super("No processed bet found with id '" + betId + "'. "
                + "It may not exist or may not have contributed to a jackpot yet.");
    }
}
