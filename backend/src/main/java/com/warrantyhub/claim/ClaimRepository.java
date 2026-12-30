package com.warrantyhub.claim;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {

    List<Claim> findTop100ByOrderByCreatedAtDesc();

    List<Claim> findTop100ByStatusOrderByCreatedAtDesc(ClaimStatus status);
}
