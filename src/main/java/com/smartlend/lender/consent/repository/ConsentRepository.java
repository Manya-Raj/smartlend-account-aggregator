
package com.smartlend.lender.consent.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartlend.lender.consent.entity.Consent;

public interface ConsentRepository extends JpaRepository<Consent, UUID> {

    Optional<Consent> findByLoanApplicationId(UUID loanApplicationId);

}
