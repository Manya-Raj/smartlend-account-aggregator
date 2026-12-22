
package com.smartlend.lender.loan.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.smartlend.lender.loan.dto.LoanApplicationRequest;
import com.smartlend.lender.loan.dto.LoanApplicationResponse;
import com.smartlend.lender.loan.service.LoanApplicationService;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/loans")
public class LoanApplicationController {

    private final LoanApplicationService loanService;

    public LoanApplicationController(LoanApplicationService loanService) {
        this.loanService = loanService;
    }

    // Create a new loan application
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanApplicationResponse createLoan(
            @Valid @RequestBody LoanApplicationRequest request) {

        return loanService.createLoan(request);
    }

    // Get all loan applications
    @GetMapping
    public List<LoanApplicationResponse> getAllLoans() {

        return loanService.getAllLoans();
    }

    // Get loan application by ID
    @GetMapping("/{id}")
    public LoanApplicationResponse getLoanById(
            @PathVariable UUID id) {

        return loanService.getLoanById(id);
    }
    

    // Update an existing loan application
    @PutMapping("/{id}")
    public LoanApplicationResponse updateLoan(
            @PathVariable UUID id,
            @Valid @RequestBody LoanApplicationRequest request) {

        return loanService.updateLoan(id, request);
    }

@DeleteMapping("/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void deleteLoan(@PathVariable UUID id) {

    loanService.deleteLoan(id);
}

}
