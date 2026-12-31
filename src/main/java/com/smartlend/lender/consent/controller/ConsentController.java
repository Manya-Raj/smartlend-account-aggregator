
package com.smartlend.lender.consent.controller;

import java.util.UUID;
import java.util.List;
import com.smartlend.lender.consent.dto.ConsentAuditResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.smartlend.lender.consent.dto.ConsentRequest;
import com.smartlend.lender.consent.dto.ConsentResponse;
import com.smartlend.lender.consent.entity.Consent;
import com.smartlend.lender.consent.entity.ConsentStatus;
import com.smartlend.lender.consent.service.ConsentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/consents")
public class ConsentController {

    private final ConsentService consentService;

    public ConsentController(ConsentService consentService) {
        this.consentService = consentService;
    }

    // Create a consent request
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConsentResponse createConsent(
            @Valid @RequestBody ConsentRequest request) {

        Consent consent = consentService.createConsent(
                request.getLoanApplicationId());

        return mapToResponse(consent);
    }

    // Get consent by ID
    @GetMapping("/{id}")
    public ConsentResponse getConsentById(@PathVariable UUID id) {

        Consent consent = consentService.getConsentById(id);

        return mapToResponse(consent);
    }

    // Approve or reject consent
    @PutMapping("/{id}/status")
    public ConsentResponse updateConsentStatus(
            @PathVariable UUID id,
            @RequestParam ConsentStatus status) {

        Consent consent = consentService.updateConsentStatus(id, status);

        return mapToResponse(consent);
    }
    // Revoke an approved consent
    @PutMapping("/{id}/revoke")
    public ConsentResponse revokeConsent(@PathVariable UUID id) {

        Consent consent = consentService.revokeConsent(id);

        return mapToResponse(consent);
    }

    // Get complete audit history for a consent
    @GetMapping("/{id}/audit")
    public List<ConsentAuditResponse> getConsentAuditHistory(
            @PathVariable UUID id) {

        return consentService.getConsentAuditHistory(id);
    }


    // Convert Entity into Response DTO
    private ConsentResponse mapToResponse(Consent consent) {

        ConsentResponse response = new ConsentResponse();

        response.setId(consent.getId());
        response.setLoanApplicationId(
                consent.getLoanApplication().getId());
        response.setStatus(consent.getStatus());
        response.setRequestedAt(consent.getRequestedAt());
        response.setRespondedAt(consent.getRespondedAt());
        response.setExpiresAt(consent.getExpiresAt());

        return response;
    }
}
