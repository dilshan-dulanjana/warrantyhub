package com.warrantyhub.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String customerName;
    private String productName;
    private String serialNumber;
    private String issue;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    private Instant createdAt;

    /** Optimistic lock: two people changing the same claim cannot silently overwrite each other. */
    @Version
    private long version;

    protected Claim() {
    }

    public Claim(String customerName, String productName, String serialNumber, String issue) {
        this.customerName = customerName;
        this.productName = productName;
        this.serialNumber = serialNumber;
        this.issue = issue;
        this.status = ClaimStatus.SUBMITTED;
        this.createdAt = Instant.now();
    }

    public void moveTo(ClaimStatus next) {
        if (!status.canMoveTo(next)) {
            throw new InvalidTransitionException(status, next);
        }
        status = next;
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getProductName() {
        return productName;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public String getIssue() {
        return issue;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
