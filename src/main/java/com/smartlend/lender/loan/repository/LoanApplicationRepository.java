package com.smartlend.lender.loan.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartlend.lender.loan.entity.LoanApplication;

public interface LoanApplicationRepository
        extends JpaRepository<LoanApplication, UUID> {

}