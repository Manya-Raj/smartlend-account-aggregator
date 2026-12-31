
package com.smartlend.lender.consent.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smartlend.lender.consent.dto.ConsentAuditResponse;
import com.smartlend.lender.consent.entity.Consent;
import com.smartlend.lender.consent.entity.ConsentAudit;
import com.smartlend.lender.consent.entity.ConsentStatus;
import com.smartlend.lender.consent.repository.ConsentAuditRepository;
import com.smartlend.lender.consent.repository.ConsentRepository;
import com.smartlend.lender.loan.repository.LoanApplicationRepository;

@ExtendWith(MockitoExtension.class)
class ConsentServiceTest {

    @Mock
    private ConsentRepository consentRepository;

    @Mock
    private LoanApplicationRepository loanRepository;

    @Mock
    private ConsentAuditRepository auditRepository;

    private ConsentService consentService;
    private UUID consentId;
    private Consent consent;

    @BeforeEach
    void setUp() {
        consentService = new ConsentService(
                consentRepository,
                loanRepository,
                auditRepository
        );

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
        verify(auditRepository).save(any(ConsentAudit.class));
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
        verify(auditRepository, never()).save(any());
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
        verify(auditRepository, never()).save(any());
    }

    @Test
    void shouldReturnConsentAuditHistory() {

        // Arrange
        ConsentAudit audit = new ConsentAudit();

        audit.setConsent(consent);
        audit.setPreviousStatus(ConsentStatus.PENDING);
        audit.setNewStatus(ConsentStatus.APPROVED);
        audit.setTriggerSource("MANUAL_UPDATE");

        when(consentRepository.findById(consentId))
                .thenReturn(Optional.of(consent));

        when(auditRepository.findByConsentIdOrderByChangedAtAsc(consentId))
                .thenReturn(List.of(audit));

        // Act
        List<ConsentAuditResponse> result =
                consentService.getConsentAuditHistory(consentId);

        // Assert
        assertEquals(1, result.size());

        ConsentAuditResponse response = result.get(0);

        assertEquals(ConsentStatus.PENDING, response.getPreviousStatus());
        assertEquals(ConsentStatus.APPROVED, response.getNewStatus());
        assertEquals("MANUAL_UPDATE", response.getTriggerSource());

        verify(consentRepository).findById(consentId);

        verify(auditRepository)
                .findByConsentIdOrderByChangedAtAsc(consentId);
    }

    @Test
void shouldRevokeApprovedConsent() {

    // Arrange
    consent.setStatus(ConsentStatus.APPROVED);

    when(consentRepository.findById(consentId))
            .thenReturn(Optional.of(consent));

    when(consentRepository.save(consent))
            .thenReturn(consent);

    // Act
    Consent result = consentService.revokeConsent(consentId);

    // Assert
    assertEquals(ConsentStatus.REVOKED, result.getStatus());
    assertNotNull(result.getRespondedAt());

    verify(consentRepository).save(consent);
    verify(auditRepository).save(any(ConsentAudit.class));
}

@Test
void shouldRejectRevocationOfPendingConsent() {

    // Arrange
    when(consentRepository.findById(consentId))
            .thenReturn(Optional.of(consent));

    // Act and Assert
    assertThrows(IllegalStateException.class,
            () -> consentService.revokeConsent(consentId));

    assertEquals(ConsentStatus.PENDING, consent.getStatus());

    verify(consentRepository, never()).save(any());
    verify(auditRepository, never()).save(any());
}

@Test
void shouldExpirePendingConsents() {

    // Arrange
    consent.setStatus(ConsentStatus.PENDING);
    consent.setExpiresAt(LocalDateTime.now().minusDays(1));

    when(consentRepository.findByStatusAndExpiresAtBefore(
            eq(ConsentStatus.PENDING),
            any(LocalDateTime.class)))
            .thenReturn(List.of(consent));

    when(consentRepository.save(consent))
            .thenReturn(consent);

    // Act
    int expiredCount = consentService.expirePendingConsents();

    // Assert
    assertEquals(1, expiredCount);
    assertEquals(ConsentStatus.EXPIRED, consent.getStatus());

    verify(consentRepository).save(consent);
    verify(auditRepository).save(any(ConsentAudit.class));
}
}
