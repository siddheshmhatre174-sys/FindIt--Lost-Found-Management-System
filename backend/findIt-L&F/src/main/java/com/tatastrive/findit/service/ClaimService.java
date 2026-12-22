package com.tatastrive.findit.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tatastrive.findit.entity.Claim;
import com.tatastrive.findit.entity.Item;
import com.tatastrive.findit.entity.User;
import com.tatastrive.findit.enums.ClaimStatus;
import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.exception.ResourceNotFoundException;
import com.tatastrive.findit.repository.ClaimRepository;
import com.tatastrive.findit.repository.ItemRepository;
import com.tatastrive.findit.repository.UserRepository;




@Service
@Transactional
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public ClaimService(
            ClaimRepository claimRepository,
            ItemRepository itemRepository,
            UserRepository userRepository) {

        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    // Submit ownership claim
    public Claim submitClaim(
            Claim claim,
            Long itemId,
            String claimantEmail) {

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Item not found"));

        User claimant = userRepository.findByEmail(claimantEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (item.getItemStatus() != ItemStatus.FOUND) {
            throw new IllegalStateException(
                    "Only available found items can be claimed");
        }

        if (item.getUser().getId().equals(claimant.getId())) {
            throw new IllegalArgumentException(
                    "You cannot claim your own reported item");
        }

        if (claim.getProofDetails() == null ||
                claim.getProofDetails().isBlank()) {
            throw new IllegalArgumentException(
                    "Ownership proof details are required");
        }

        boolean alreadyClaimed =
                claimRepository.existsByItemIdAndClaimantIdAndClaimStatus(
                        itemId,
                        claimant.getId(),
                        ClaimStatus.PENDING);

        if (alreadyClaimed) {
            throw new IllegalStateException(
                    "You already have a pending claim for this item");
        }

        claim.setItem(item);
        claim.setClaimant(claimant);
        claim.setClaimStatus(ClaimStatus.PENDING);
        claim.setAdminRemarks(null);

        return claimRepository.save(claim);
    }

    // Get all claims - admin use
    @Transactional(readOnly = true)
    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    // Get claim by ID
    @Transactional(readOnly = true)
    public Claim getClaimById(Long id) {

        return claimRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Claim not found"));
    }

    // Get claims submitted by authenticated user
    @Transactional(readOnly = true)
    public List<Claim> getClaimsByUser(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return claimRepository.findByClaimantId(user.getId());
    }

    // Approve claim - admin use
    public Claim approveClaim(Long claimId, String remarks) {

        Claim claim = getClaimById(claimId);

        Item item = claim.getItem();

        if (claim.getClaimStatus() != ClaimStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending claims can be approved");
        }

        if (item.getItemStatus() != ItemStatus.FOUND) {
            throw new IllegalStateException(
                    "Item is no longer available");
        }

        claim.setClaimStatus(ClaimStatus.APPROVED);
        claim.setAdminRemarks(remarks);

        item.setItemStatus(ItemStatus.CLAIMED);

        // Reject other pending claims for this item
        List<Claim> otherClaims =
                claimRepository.findByItemIdAndClaimStatus(
                        item.getId(),
                        ClaimStatus.PENDING);

        for (Claim other : otherClaims) {

            if (!other.getId().equals(claimId)) {

                other.setClaimStatus(ClaimStatus.REJECTED);

                other.setAdminRemarks(
                        "Another ownership claim was approved");

                claimRepository.save(other);
            }
        }

        itemRepository.save(item);

        return claimRepository.save(claim);
    }

    // Reject claim - admin use
    public Claim rejectClaim(Long claimId, String remarks) {

        Claim claim = getClaimById(claimId);

        if (claim.getClaimStatus() != ClaimStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending claims can be rejected");
        }

        claim.setClaimStatus(ClaimStatus.REJECTED);
        claim.setAdminRemarks(remarks);

        return claimRepository.save(claim);
    }
}
