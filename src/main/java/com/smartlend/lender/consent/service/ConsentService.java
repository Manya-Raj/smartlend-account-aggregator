
package com.smartlend.lender.consent.service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

import com.smartlend.lender.consent.entity.Consent;
import com.smartlend.lender.consent.entity.ConsentAudit;
import com.smartlend.lender.consent.entity.ConsentStatus;
import com.smartlend.lender.consent.repository.ConsentAuditRepository;
import com.smartlend.lender.consent.repository.ConsentRepository;
import com.smartlend.lender.exception.ResourceNotFoundException;
import com.smartlend.lender.loan.entity.LoanApplication;
import com.smartlend.lender.loan.repository.LoanApplicationRepository;
import com.smartlend.lender.consent.dto.ConsentAuditResponse;

@Service
@Transactional
public class ConsentService {

    private final ConsentRepository consentRepository;
    private final LoanApplicationRepository loanRepository;
    private final ConsentAuditRepository auditRepository;

    public ConsentService(
            ConsentRepository consentRepository,
            LoanApplicationRepository loanRepository,
            ConsentAuditRepository auditRepository) {

        this.consentRepository = consentRepository;
        this.loanRepository = loanRepository;
        this.auditRepository = auditRepository;
    }

    // Create a consent request for a loan application
    public Consent createConsent(UUID loanApplicationId) {

        LoanApplication loan = loanRepository.findById(loanApplicationId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Loan application not found with ID: " + loanApplicationId
                    )
                );

        if (consentRepository.findByLoanApplicationId(loanApplicationId).isPresent()) {
            throw new IllegalStateException(
                "Consent already exists for this loan application"
            );
        }

        Consent consent = new Consent();
        consent.setLoanApplication(loan);
        consent.setStatus(ConsentStatus.PENDING);
        consent.setExpiresAt(LocalDateTime.now().plusDays(7));

        Consent savedConsent = consentRepository.save(consent);

        recordAudit(
            savedConsent,
            null,
            ConsentStatus.PENDING,
            "CONSENT_CREATED"
        );

        return savedConsent;
    }

    // Get consent by ID
    @Transactional(readOnly = true)
    public Consent getConsentById(UUID consentId) {

        return consentRepository.findById(consentId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Consent not found with ID: " + consentId
                    )
                );
    }

    // Manually approve or reject consent
    public Consent updateConsentStatus(
            UUID consentId, ConsentStatus newStatus) {

        Consent consent = getConsentById(consentId);

        return changeConsentStatus(
            consent,
            newStatus,
            "MANUAL_UPDATE"
        );
    }

    // Automatically check for expired consents every minute
    @Scheduled(fixedDelay = 60000)
    public void expirePendingConsentsAutomatically() {
        int expiredCount = expirePendingConsents();

        if (expiredCount > 0) {
            System.out.println(
                "Automatically expired " + expiredCount + " consent(s)."
            );
        }
    }
    // Revoke an already approved consent
    public Consent revokeConsent(UUID consentId) {

        Consent consent = getConsentById(consentId);

        // Only approved consent can be revoked
        if (consent.getStatus() != ConsentStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only approved consents can be revoked"
            );
        }

        ConsentStatus previousStatus = consent.getStatus();

        consent.setStatus(ConsentStatus.REVOKED);
        consent.setRespondedAt(LocalDateTime.now());

        Consent savedConsent = consentRepository.save(consent);

        // Record revocation in audit history
        recordAudit(
                savedConsent,
                previousStatus,
                ConsentStatus.REVOKED,
                "CONSENT_REVOKED"
        );

        return savedConsent;
    }

    // Process Account Aggregator consent notification
    public Consent processConsentNotification(
            UUID consentId, ConsentStatus newStatus) {

        Consent consent = getConsentById(consentId);

        if (newStatus != ConsentStatus.APPROVED
                && newStatus != ConsentStatus.REJECTED) {
            throw new IllegalArgumentException(
                "Consent can only be approved or rejected"
            );
        }

        // Repeated notification with the same status is idempotent.
        if (consent.getStatus() == newStatus) {
            return consent;
        }

        return changeConsentStatus(
            consent,
            newStatus,
            "AA_NOTIFICATION"
        );
    }

    // Common method for changing consent status and recording audit
    private Consent changeConsentStatus(
            Consent consent,
            ConsentStatus newStatus,
            String triggerSource) {

        if (consent.getStatus() != ConsentStatus.PENDING) {
            throw new IllegalStateException(
                "Only pending consent requests can be updated"
            );
        }

        if (newStatus != ConsentStatus.APPROVED
                && newStatus != ConsentStatus.REJECTED) {
            throw new IllegalArgumentException(
                "Consent can only be approved or rejected"
            );
        }

        if (consent.getExpiresAt().isBefore(LocalDateTime.now())) {

            ConsentStatus previousStatus = consent.getStatus();

            consent.setStatus(ConsentStatus.EXPIRED);

            Consent savedConsent = consentRepository.save(consent);

            recordAudit(
                savedConsent,
                previousStatus,
                ConsentStatus.EXPIRED,
                "CONSENT_EXPIRED"
            );

            return savedConsent;
        }

        ConsentStatus previousStatus = consent.getStatus();

        consent.setStatus(newStatus);
        consent.setRespondedAt(LocalDateTime.now());

        Consent savedConsent = consentRepository.save(consent);

        recordAudit(
            savedConsent,
            previousStatus,
            newStatus,
            triggerSource
        );

        return savedConsent;
    }

    // Automatically expire all pending consents whose expiry time has passed
    public int expirePendingConsents() {

        LocalDateTime currentTime = LocalDateTime.now();

        // Find all pending consents that have expired
        List<Consent> expiredConsents =
                consentRepository.findByStatusAndExpiresAtBefore(
                        ConsentStatus.PENDING,
                        currentTime
                );

        // Update each consent and record its audit history
        for (Consent consent : expiredConsents) {

            consent.setStatus(ConsentStatus.EXPIRED);

            Consent savedConsent = consentRepository.save(consent);

            recordAudit(
                    savedConsent,
                    ConsentStatus.PENDING,
                    ConsentStatus.EXPIRED,
                    "CONSENT_EXPIRED"
            );
        }

        // Return the number of expired consents
        return expiredConsents.size();
    }
    
    // Get complete audit history for a consent
    @Transactional(readOnly = true)
    public List<ConsentAuditResponse> getConsentAuditHistory(UUID consentId) {

        // First, verify that the consent exists
        getConsentById(consentId);

        // Retrieve audit records in chronological order
        List<ConsentAudit> auditRecords =
                auditRepository.findByConsentIdOrderByChangedAtAsc(consentId);

        // Convert entity records into response DTOs
        return auditRecords.stream()
                .map(audit -> {
                    ConsentAuditResponse response =
                            new ConsentAuditResponse();

                    response.setId(audit.getId());
                    response.setPreviousStatus(audit.getPreviousStatus());
                    response.setNewStatus(audit.getNewStatus());
                    response.setTriggerSource(audit.getTriggerSource());
                    response.setChangedAt(audit.getChangedAt());

                    return response;
                })
                .collect(Collectors.toList());
    }


    // Save consent status change in audit table
    private void recordAudit(
            Consent consent,
            ConsentStatus previousStatus,
            ConsentStatus newStatus,
            String triggerSource) {

        ConsentAudit audit = new ConsentAudit();

        audit.setConsent(consent);
        audit.setPreviousStatus(previousStatus);
        audit.setNewStatus(newStatus);
        audit.setTriggerSource(triggerSource);

        auditRepository.save(audit);
    }
}
