package com.smartlend.lender.consent.controller;

import org.springframework.web.bind.annotation.*;

import com.smartlend.lender.consent.dto.ConsentNotificationRequest;
import com.smartlend.lender.consent.dto.ConsentResponse;
import com.smartlend.lender.consent.entity.Consent;
import com.smartlend.lender.consent.service.ConsentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aa/consent")
public class ConsentNotificationController {

    private final ConsentService consentService;

    public ConsentNotificationController(ConsentService consentService) {
        this.consentService = consentService;
    }

    @PostMapping("/notification")
    public ConsentResponse receiveNotification(
            @Valid @RequestBody ConsentNotificationRequest request) {

    	Consent consent = consentService.processConsentNotification(
    	        request.getConsentId(), request.getStatus());

        ConsentResponse response = new ConsentResponse();
        response.setId(consent.getId());
        response.setLoanApplicationId(consent.getLoanApplication().getId());
        response.setStatus(consent.getStatus());
        response.setRequestedAt(consent.getRequestedAt());
        response.setRespondedAt(consent.getRespondedAt());
        response.setExpiresAt(consent.getExpiresAt());

        return response;
    }
}