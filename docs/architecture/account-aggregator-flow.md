Project name : SmartLend (Consent-Based Lending and Credit Risk Assessment System)

The project simulates how an Indian lender obtains a borrower's financial information through the Account Aggregator ecosystem, analyzes bank transactions, and generates an explainable lending decision.

How the real system works, simply: the lender (called an FIU) asks an Account Aggregator (AA) for
consent. The borrower approves it in the AA's app. The AA then fetches the data from the borrower's bank
(called an FIP) and passes it to the lender in encrypted form.

There are basically four participants in our system :
 1. Borrower - requests for loan and gives consent to access their bank details
 2. Lender - one who gives loan and requests for Financial Informations
 3. Account Aggregator (AA) - manages consent and facilitates data sharing
 4. Financial Information Provider (FIP) -  the bank holding financial information


Sequence Diagram for architecture flow:
    actor B as Borrower
    participant L as Lender (FIU)
    participant A as Account Aggregator
    participant F as Bank (FIP)

    B->>L: Apply for loan
    L->>A: Create consent request
    A-->>L: Consent request created
    A->>B: Display consent request
    B->>A: Approve consent
    A-->>L: Consent notification
    L->>A: Send financial information request
    A->>F: Request bank data
    F-->>A: Encrypted financial data
    A-->>L: Data ready notification
    L->>A: Fetch financial data
    A-->>L: Encrypted bank statements
    L->>L: Decrypt and analyze data
    L->>L: Calculate credit risk score
    L->>L: Generate decision and reasons
    L-->>B: Display loan decision


  