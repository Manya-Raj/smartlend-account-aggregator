
package com.smartlend.lender.consent.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartlend.lender.consent.entity.Consent;
import com.smartlend.lender.consent.entity.ConsentStatus;

public interface ConsentRepository extends JpaRepository<Consent, UUID> {

    Optional<Consent> findByLoanApplicationId(UUID loanApplicationId);

    // Find pending consents whose expiry date has passed
    List<Consent> findByStatusAndExpiresAtBefore(
            ConsentStatus status,
            LocalDateTime currentTime
    );
}
