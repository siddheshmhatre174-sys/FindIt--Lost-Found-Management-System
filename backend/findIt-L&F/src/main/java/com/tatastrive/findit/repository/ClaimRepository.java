package com.tatastrive.findit.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tatastrive.findit.entity.Claim;
import com.tatastrive.findit.enums.ClaimStatus;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByClaimantId(Long claimantId);

    List<Claim> findByItemId(Long itemId);

    List<Claim> findByClaimStatus(ClaimStatus claimStatus);

    List<Claim> findByClaimantIdAndClaimStatus(
            Long claimantId,
            ClaimStatus claimStatus
            

    );
    boolean existsByItemIdAndClaimantIdAndClaimStatus(
            Long itemId,
            Long claimantId,
            ClaimStatus claimStatus
    );

    List<Claim> findByItemIdAndClaimStatus(
            Long itemId,
            ClaimStatus claimStatus
    );

    long countByClaimStatus(ClaimStatus claimStatus);

    long countByClaimantId(Long claimantId);

    long countByClaimantIdAndClaimStatus(Long claimantId, ClaimStatus claimStatus);
}

