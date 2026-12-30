package com.warrantyhub.claim;

public enum ClaimStatus {
    SUBMITTED,
    IN_REVIEW,
    APPROVED,
    REJECTED,
    CLOSED;

    public boolean canMoveTo(ClaimStatus next) {
        return switch (this) {
            case SUBMITTED -> next == IN_REVIEW;
            case IN_REVIEW -> next == APPROVED || next == REJECTED;
            case APPROVED, REJECTED -> next == CLOSED;
            case CLOSED -> false;
        };
    }
}
