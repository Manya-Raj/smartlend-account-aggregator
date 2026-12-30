
package com.smartlend.lender.consent.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "consent_audit")
public class ConsentAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consent_id", nullable = false)
    private Consent consent;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30)
    private ConsentStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private ConsentStatus newStatus;

    @Column(name = "trigger_source", nullable = false, length = 50)
    private String triggerSource;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    public ConsentAudit() {
    }

    @PrePersist
    protected void onCreate() {
        changedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public Consent getConsent() {
        return consent;
    }

    public void setConsent(Consent consent) {
        this.consent = consent;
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
}
