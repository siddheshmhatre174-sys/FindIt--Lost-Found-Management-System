package com.tatastrive.findit.dto;

import com.tatastrive.findit.enums.Role;

public class AdminUserResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private String mobileNumber;
    private boolean active;

    public AdminUserResponse() {
    }

    // Constructor with all six fields
    public AdminUserResponse(
            Long id,
            String name,
            String email,
            Role role,
            String mobileNumber,
            boolean active) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.mobileNumber = mobileNumber;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
