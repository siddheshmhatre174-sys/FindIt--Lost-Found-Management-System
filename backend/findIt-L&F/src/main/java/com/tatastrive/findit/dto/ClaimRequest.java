package com.tatastrive.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClaimRequest {

    @NotBlank(message = "Proof details are required")
    @Size(max = 2000, message = "Proof details cannot exceed 2000 characters")
    private String proofDetails;

    private String proofImagePath;

    public ClaimRequest() {
    }

    public ClaimRequest(String proofDetails, String proofImagePath) {
        this.proofDetails = proofDetails;
        this.proofImagePath = proofImagePath;
    }

    public String getProofDetails() {
        return proofDetails;
    }

    public void setProofDetails(String proofDetails) {
        this.proofDetails = proofDetails;
    }

    public String getProofImagePath() {
        return proofImagePath;
    }

    public void setProofImagePath(String proofImagePath) {
        this.proofImagePath = proofImagePath;
    }
}

