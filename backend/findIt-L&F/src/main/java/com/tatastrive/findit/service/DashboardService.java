package com.tatastrive.findit.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tatastrive.findit.dto.DashboardResponse;
import com.tatastrive.findit.enums.ClaimStatus;
import com.tatastrive.findit.enums.ItemStatus;
import com.tatastrive.findit.enums.ItemType;
import com.tatastrive.findit.enums.Role;
import com.tatastrive.findit.exception.ResourceNotFoundException;
import com.tatastrive.findit.repository.ClaimRepository;
import com.tatastrive.findit.repository.ItemRepository;
import com.tatastrive.findit.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final UserRepository users;
    private final ItemRepository items;
    private final ClaimRepository claims;

    public DashboardService(UserRepository users, ItemRepository items, ClaimRepository claims) {
        this.users = users;
        this.items = items;
        this.claims = claims;
    }

    public DashboardResponse getAdminDashboard() {
        DashboardResponse d = new DashboardResponse();
        d.setTotalUsers(users.countByRole(Role.USER));
        d.setActiveUsers(users.countByRoleAndActive(Role.USER, true));
        d.setInactiveUsers(users.countByRoleAndActive(Role.USER, false));
        d.setTotalItems(items.count());
        d.setLostItems(items.countByItemType(ItemType.LOST));
        d.setFoundItems(items.countByItemType(ItemType.FOUND));
        d.setClaimedItems(items.countByItemStatus(ItemStatus.CLAIMED));
        d.setReturnedItems(items.countByItemStatus(ItemStatus.RETURNED));
        d.setTotalClaims(claims.count());
        d.setPendingClaims(claims.countByClaimStatus(ClaimStatus.PENDING));
        d.setApprovedClaims(claims.countByClaimStatus(ClaimStatus.APPROVED));
        d.setRejectedClaims(claims.countByClaimStatus(ClaimStatus.REJECTED));
        return d;
    }

    public DashboardResponse getUserDashboard(String email) {
        var user = users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        Long id = user.getId();
        DashboardResponse d = new DashboardResponse();
        d.setTotalItems(items.findByUserId(id).size());
        d.setLostItems(items.countByUserIdAndItemStatus(id, ItemStatus.LOST));
        d.setFoundItems(items.countByUserIdAndItemStatus(id, ItemStatus.FOUND));
        d.setClaimedItems(items.countByUserIdAndItemStatus(id, ItemStatus.CLAIMED));
        d.setReturnedItems(items.countByUserIdAndItemStatus(id, ItemStatus.RETURNED));
        d.setTotalClaims(claims.countByClaimantId(id));
        d.setPendingClaims(claims.countByClaimantIdAndClaimStatus(id, ClaimStatus.PENDING));
        d.setApprovedClaims(claims.countByClaimantIdAndClaimStatus(id, ClaimStatus.APPROVED));
        d.setRejectedClaims(claims.countByClaimantIdAndClaimStatus(id, ClaimStatus.REJECTED));
        return d;
    }
}
