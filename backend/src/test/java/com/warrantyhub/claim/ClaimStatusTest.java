package com.warrantyhub.claim;

import static com.warrantyhub.claim.ClaimStatus.APPROVED;
import static com.warrantyhub.claim.ClaimStatus.CLOSED;
import static com.warrantyhub.claim.ClaimStatus.IN_REVIEW;
import static com.warrantyhub.claim.ClaimStatus.REJECTED;
import static com.warrantyhub.claim.ClaimStatus.SUBMITTED;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ClaimStatusTest {

    private static final Map<ClaimStatus, Set<ClaimStatus>> ALLOWED = Map.of(
            SUBMITTED, Set.of(IN_REVIEW),
            IN_REVIEW, Set.of(APPROVED, REJECTED),
            APPROVED, Set.of(CLOSED),
            REJECTED, Set.of(CLOSED),
            CLOSED, Set.of());

    @Test
    void allowsOnlyTheDocumentedTransitions() {
        for (ClaimStatus from : ClaimStatus.values()) {
            for (ClaimStatus to : ClaimStatus.values()) {
                assertThat(from.canMoveTo(to))
                        .as("%s -> %s", from, to)
                        .isEqualTo(ALLOWED.get(from).contains(to));
            }
        }
    }
}
