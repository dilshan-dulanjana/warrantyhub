package com.warrantyhub.claim;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(@Valid @RequestBody NewClaim body) {
        return ClaimResponse.from(service.submit(
                body.customerName(), body.productName(), body.serialNumber(), body.issue()));
    }

    @GetMapping
    public List<ClaimResponse> list(@RequestParam(required = false) ClaimStatus status) {
        return service.latest(status).stream().map(ClaimResponse::from).toList();
    }

    @PatchMapping("/{id}/status")
    public ClaimResponse changeStatus(@PathVariable UUID id, @Valid @RequestBody StatusChange body) {
        return ClaimResponse.from(service.changeStatus(id, body.status()));
    }

    public record NewClaim(
            @NotBlank @Size(max = 120) String customerName,
            @NotBlank @Size(max = 120) String productName,
            @NotBlank @Size(max = 60) String serialNumber,
            @NotBlank @Size(max = 2000) String issue) {
    }

    public record StatusChange(@NotNull ClaimStatus status) {
    }

    public record ClaimResponse(
            UUID id,
            String customerName,
            String productName,
            String serialNumber,
            String issue,
            ClaimStatus status,
            Instant createdAt) {

        static ClaimResponse from(Claim c) {
            return new ClaimResponse(c.getId(), c.getCustomerName(), c.getProductName(),
                    c.getSerialNumber(), c.getIssue(), c.getStatus(), c.getCreatedAt());
        }
    }
}
