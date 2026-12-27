
package com.smartlend.lender.consent.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.smartlend.lender.consent.entity.Consent;
import com.smartlend.lender.consent.entity.ConsentStatus;
import com.smartlend.lender.consent.repository.ConsentRepository;
import com.smartlend.lender.exception.ResourceNotFoundException;
import com.smartlend.lender.loan.entity.LoanApplication;
import com.smartlend.lender.loan.repository.LoanApplicationRepository;

@Service
public class ConsentService {

    private final ConsentRepository consentRepository;
    private final LoanApplicationRepository loanRepository;

    public ConsentService(
            ConsentRepository consentRepository,
            LoanApplicationRepository loanRepository) {

        this.consentRepository = consentRepository;
        this.loanRepository = loanRepository;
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

        return consentRepository.save(consent);
    }

    // Get consent by ID
    public Consent getConsentById(UUID consentId) {

        return consentRepository.findById(consentId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Consent not found with ID: " + consentId
                    )
                );
    }

    // Approve or reject consent
    public Consent updateConsentStatus(
            UUID consentId, ConsentStatus newStatus) {

        Consent consent = getConsentById(consentId);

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
            consent.setStatus(ConsentStatus.EXPIRED);
            return consentRepository.save(consent);
        }

        consent.setStatus(newStatus);
        consent.setRespondedAt(LocalDateTime.now());

        return consentRepository.save(consent);
    }
    
    public Consent processConsentNotification(
            UUID consentId, ConsentStatus newStatus) {

        Consent consent = getConsentById(consentId);

        if (newStatus != ConsentStatus.APPROVED
                && newStatus != ConsentStatus.REJECTED) {
            throw new IllegalArgumentException(
                "Consent can only be approved or rejected"
            );
        }

        if (consent.getStatus() == newStatus) {
            return consent;
        }

        return updateConsentStatus(consentId, newStatus);
    }
}
