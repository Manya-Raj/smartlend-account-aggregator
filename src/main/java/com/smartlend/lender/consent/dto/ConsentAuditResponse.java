
package com.smartlend.lender.consent.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.smartlend.lender.consent.entity.ConsentStatus;

public class ConsentAuditResponse {

    private UUID id;
    private ConsentStatus previousStatus;
    private ConsentStatus newStatus;
    private String triggerSource;
    private LocalDateTime changedAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ConsentStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(ConsentStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public ConsentStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(ConsentStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getTriggerSource() {
        return triggerSource;
    }

    public void setTriggerSource(String triggerSource) {
        this.triggerSource = triggerSource;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
