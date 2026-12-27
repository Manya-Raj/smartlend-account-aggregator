package com.smartlend.lender.consent.dto;

import java.util.UUID;

import com.smartlend.lender.consent.entity.ConsentStatus;

import jakarta.validation.constraints.NotNull;

public class ConsentNotificationRequest {

    @NotNull
    private UUID consentId;

    @NotNull
    private ConsentStatus status;

    public UUID getConsentId() {
        return consentId;
    }

    public void setConsentId(UUID consentId) {
        this.consentId = consentId;
    }

    public ConsentStatus getStatus() {
        return status;
    }

    public void setStatus(ConsentStatus status) {
        this.status = status;
    }
}