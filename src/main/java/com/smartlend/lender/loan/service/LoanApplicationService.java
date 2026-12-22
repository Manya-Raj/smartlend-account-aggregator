
package com.smartlend.lender.loan.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.smartlend.lender.exception.ResourceNotFoundException;
import com.smartlend.lender.loan.dto.LoanApplicationRequest;
import com.smartlend.lender.loan.dto.LoanApplicationResponse;
import com.smartlend.lender.loan.entity.LoanApplication;
import com.smartlend.lender.loan.repository.LoanApplicationRepository;

@Service
public class LoanApplicationService {

    private final LoanApplicationRepository loanRepository;

    public LoanApplicationService(LoanApplicationRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

    // Create a new loan application
    public LoanApplicationResponse createLoan(LoanApplicationRequest request) {

        LoanApplication loanApplication = new LoanApplication();

        loanApplication.setBorrowerName(request.getBorrowerName());
        loanApplication.setBorrowerEmail(request.getBorrowerEmail());
        loanApplication.setRequestedAmount(request.getRequestedAmount());
        loanApplication.setPurpose(request.getPurpose());

        LoanApplication savedLoan = loanRepository.save(loanApplication);

        return mapToResponse(savedLoan);
    }

    // Get all loan applications
    public List<LoanApplicationResponse> getAllLoans() {

        return loanRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get loan application by ID
    public LoanApplicationResponse getLoanById(UUID id) {

        LoanApplication loan = loanRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Loan application not found with ID: " + id
                    )
                );

        return mapToResponse(loan);
    }

    // Update an existing loan application
    public LoanApplicationResponse updateLoan(
            UUID id, LoanApplicationRequest request) {

        LoanApplication loan = loanRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Loan application not found with ID: " + id
                    )
                );

        loan.setBorrowerName(request.getBorrowerName());
        loan.setBorrowerEmail(request.getBorrowerEmail());
        loan.setRequestedAmount(request.getRequestedAmount());
        loan.setPurpose(request.getPurpose());

        LoanApplication updatedLoan = loanRepository.save(loan);

        return mapToResponse(updatedLoan);
    }

    // Delete an existing loan application
    public void deleteLoan(UUID id) {

        LoanApplication loan = loanRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Loan application not found with ID: " + id
                    )
                );

        loanRepository.delete(loan);
    }

    // Convert Entity into Response DTO
    private LoanApplicationResponse mapToResponse(LoanApplication loan) {

        LoanApplicationResponse response = new LoanApplicationResponse();

        response.setId(loan.getId());
        response.setBorrowerName(loan.getBorrowerName());
        response.setBorrowerEmail(loan.getBorrowerEmail());
        response.setRequestedAmount(loan.getRequestedAmount());
        response.setPurpose(loan.getPurpose());
        response.setStatus(loan.getStatus());
        response.setCreatedAt(loan.getCreatedAt());
        response.setUpdatedAt(loan.getUpdatedAt());

        return response;
    }
}
