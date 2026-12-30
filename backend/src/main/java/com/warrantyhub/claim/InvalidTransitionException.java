package com.warrantyhub.claim;

public class InvalidTransitionException extends RuntimeException {

    public InvalidTransitionException(ClaimStatus from, ClaimStatus to) {
        super("A claim cannot move from " + from + " to " + to);
    }
}
