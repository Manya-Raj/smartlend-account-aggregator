package com.smartlend.lender.consent.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smartlend.lender.consent.entity.Consent;
import com.smartlend.lender.consent.entity.ConsentStatus;
import com.smartlend.lender.consent.repository.ConsentRepository;
import com.smartlend.lender.loan.repository.LoanApplicationRepository;

@ExtendWith(MockitoExtension.class)
class ConsentServiceTest {

    @Mock
    private ConsentRepository consentRepository;

    @Mock
    private LoanApplicationRepository loanRepository;

    private ConsentService consentService;
    private UUID consentId;
    private Consent consent;

    @BeforeEach
    void setUp() {
        consentService = new ConsentService(
                consentRepository, loanRepository);

        consentId = UUID.randomUUID();
        consent = new Consent();
        consent.setStatus(ConsentStatus.PENDING);
        consent.setExpiresAt(LocalDateTime.now().plusDays(7));
    }

    @Test
    void shouldApprovePendingConsent() {
        when(consentRepository.findById(consentId))
                .thenReturn(Optional.of(consent));
        when(consentRepository.save(consent))
                .thenReturn(consent);

        Consent result = consentService.processConsentNotification(
                consentId, ConsentStatus.APPROVED);

        assertEquals(ConsentStatus.APPROVED, result.getStatus());
        assertNotNull(result.getRespondedAt());
        verify(consentRepository).save(consent);
    }

    @Test
    void shouldIgnoreDuplicateApproval() {
        LocalDateTime originalTime = LocalDateTime.now().minusHours(1);
        consent.setStatus(ConsentStatus.APPROVED);
        consent.setRespondedAt(originalTime);

        when(consentRepository.findById(consentId))
                .thenReturn(Optional.of(consent));

        Consent result = consentService.processConsentNotification(
                consentId, ConsentStatus.APPROVED);

        assertSame(consent, result);
        assertEquals(originalTime, result.getRespondedAt());
        verify(consentRepository, never()).save(any());
    }

    @Test
    void shouldRejectConflictingNotification() {
        consent.setStatus(ConsentStatus.APPROVED);

        when(consentRepository.findById(consentId))
                .thenReturn(Optional.of(consent));

        assertThrows(IllegalStateException.class,
                () -> consentService.processConsentNotification(
                        consentId, ConsentStatus.REJECTED));

        assertEquals(ConsentStatus.APPROVED, consent.getStatus());
        verify(consentRepository, never()).save(any());
    }
}