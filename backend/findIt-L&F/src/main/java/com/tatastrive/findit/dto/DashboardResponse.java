package com.tatastrive.findit.dto;

public class DashboardResponse {
    private long totalUsers, activeUsers, inactiveUsers;
    private long totalItems, lostItems, foundItems, claimedItems, returnedItems;
    private long totalClaims, pendingClaims, approvedClaims, rejectedClaims;

    public DashboardResponse() { }
    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long v) { totalUsers = v; }
    public long getActiveUsers() { return activeUsers; }
    public void setActiveUsers(long v) { activeUsers = v; }
    public long getInactiveUsers() { return inactiveUsers; }
    public void setInactiveUsers(long v) { inactiveUsers = v; }
    public long getTotalItems() { return totalItems; }
    public void setTotalItems(long v) { totalItems = v; }
    public long getLostItems() { return lostItems; }
    public void setLostItems(long v) { lostItems = v; }
    public long getFoundItems() { return foundItems; }
    public void setFoundItems(long v) { foundItems = v; }
    public long getClaimedItems() { return claimedItems; }
    public void setClaimedItems(long v) { claimedItems = v; }
    public long getReturnedItems() { return returnedItems; }
    public void setReturnedItems(long v) { returnedItems = v; }
    public long getTotalClaims() { return totalClaims; }
    public void setTotalClaims(long v) { totalClaims = v; }
    public long getPendingClaims() { return pendingClaims; }
    public void setPendingClaims(long v) { pendingClaims = v; }
    public long getApprovedClaims() { return approvedClaims; }
    public void setApprovedClaims(long v) { approvedClaims = v; }
    public long getRejectedClaims() { return rejectedClaims; }
    public void setRejectedClaims(long v) { rejectedClaims = v; }
}
