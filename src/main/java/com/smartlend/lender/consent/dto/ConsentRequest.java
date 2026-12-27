
package com.smartlend.lender.consent.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public class ConsentRequest {

    @NotNull(message = "Loan application ID is required")
    private UUID loanApplicationId;

    public UUID getLoanApplicationId() {
        return loanApplicationId;
    }

    public void setLoanApplicationId(UUID loanApplicationId) {
        this.loanApplicationId = loanApplicationId;
    }
}
