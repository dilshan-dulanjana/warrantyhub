package com.warrantyhub.claim;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimService {

    private final ClaimRepository claims;

    public ClaimService(ClaimRepository claims) {
        this.claims = claims;
    }

    @Transactional
    public Claim submit(String customerName, String productName, String serialNumber, String issue) {
        return claims.save(new Claim(customerName, productName, serialNumber, issue));
    }

    /** Newest 100 claims, optionally limited to one status. */
    @Transactional(readOnly = true)
    public List<Claim> latest(ClaimStatus status) {
        return status == null
                ? claims.findTop100ByOrderByCreatedAtDesc()
                : claims.findTop100ByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional
    public Claim changeStatus(UUID id, ClaimStatus next) {
        Claim claim = claims.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Claim " + id + " does not exist"));
        claim.moveTo(next);
        return claim;
    }
}
