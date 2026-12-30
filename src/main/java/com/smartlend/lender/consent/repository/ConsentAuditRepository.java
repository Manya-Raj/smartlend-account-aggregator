
package com.smartlend.lender.consent.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartlend.lender.consent.entity.ConsentAudit;

public interface ConsentAuditRepository extends JpaRepository<ConsentAudit, UUID> {

    List<ConsentAudit> findByConsentIdOrderByChangedAtAsc(UUID consentId);
}
