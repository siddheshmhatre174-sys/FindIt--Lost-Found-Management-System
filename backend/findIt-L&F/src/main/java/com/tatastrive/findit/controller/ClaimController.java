package com.tatastrive.findit.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tatastrive.findit.dto.ClaimRequest;
import com.tatastrive.findit.dto.ClaimResponse;
import com.tatastrive.findit.entity.Claim;
import com.tatastrive.findit.service.ClaimService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // Submit a claim for a found item
    @PostMapping("/item/{itemId}")
    public ResponseEntity<ClaimResponse> submitClaim(
            @PathVariable Long itemId,
            @Valid @RequestBody ClaimRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Claim claim = new Claim();

        claim.setProofDetails(request.getProofDetails());
        claim.setProofImagePath(request.getProofImagePath());

        Claim savedClaim = claimService.submitClaim(
                claim,
                itemId,
                jwt.getSubject()
        );

        return ResponseEntity.ok(convertToResponse(savedClaim));
    }

    // Get claims submitted by the currently logged-in user
    @GetMapping("/my-claims")
    public ResponseEntity<List<ClaimResponse>> getMyClaims(
            @AuthenticationPrincipal Jwt jwt) {

        List<ClaimResponse> responses = claimService
                .getClaimsByUser(jwt.getSubject())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // Admin: Get all claims
    @GetMapping
    public ResponseEntity<List<ClaimResponse>> getAllClaims() {

        List<ClaimResponse> responses = claimService.getAllClaims()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // Admin: Get claim by ID
    @GetMapping("/{claimId}")
    public ResponseEntity<ClaimResponse> getClaimById(
            @PathVariable Long claimId) {

        Claim claim = claimService.getClaimById(claimId);

        return ResponseEntity.ok(convertToResponse(claim));
    }

    // Admin: Approve a claim
    @PutMapping("/{claimId}/approve")
    public ResponseEntity<ClaimResponse> approveClaim(
            @PathVariable Long claimId,
            @RequestParam(required = false) String remarks) {

        Claim claim = claimService.approveClaim(claimId, remarks);

        return ResponseEntity.ok(convertToResponse(claim));
    }

    // Admin: Reject a claim
    @PutMapping("/{claimId}/reject")
    public ResponseEntity<ClaimResponse> rejectClaim(
            @PathVariable Long claimId,
            @RequestParam(required = false) String remarks) {

        Claim claim = claimService.rejectClaim(claimId, remarks);

        return ResponseEntity.ok(convertToResponse(claim));
    }

    // Convert Claim entity into ClaimResponse DTO
    private ClaimResponse convertToResponse(Claim claim) {

        ClaimResponse response = new ClaimResponse();

        response.setId(claim.getId());

        response.setItemId(claim.getItem().getId());
        response.setItemName(claim.getItem().getItemName());

        response.setClaimantId(claim.getClaimant().getId());
        response.setClaimantName(claim.getClaimant().getName());
        response.setClaimantEmail(claim.getClaimant().getEmail());

        response.setProofDetails(claim.getProofDetails());
        response.setProofImagePath(claim.getProofImagePath());

        response.setClaimStatus(claim.getClaimStatus());
        response.setAdminRemarks(claim.getAdminRemarks());
        response.setCreatedAt(claim.getCreatedAt());

        return response;
    }
}


