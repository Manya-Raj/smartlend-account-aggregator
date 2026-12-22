# Account Aggregator API Notes

## 1. Consent Creation
API: POST /Consent

Purpose:
The lender asks the Account Aggregator to initiate a consent request. The AA returns a response indicating that the request has been received and provides a consent handle.

## 2. Consent Status
API: POST /Consent/handle

Purpose:
The lender checks whether borrower has approved or rejected the consent request.The lender sends the consent handle received from the previous API.

What is consentHandle?

It is a reference used to identify and track the consent request before the final consent ID is available.

## 3. Consent Fetch
API: POST /Consent/fetch

Purpose:
Retrieve the consent artefact. The lender sends the consent identifier to identify which approved consent it wants to retrieve.

what is a consent artefact?
A consent artefact is a digitally signed record containing the details of the permission granted by borrower

## 4. Financial Information Request
API: POST /FI/request

Purpose:
Request financial information using consent.

The lender sends information such as:
- Consent ID.
- Financial Information (FI) request ID.
- Requested financial information types.
- Date range.
- Linked account references.
- Other required request metadata.


What happens after the request?
1. SmartLend sends POST /FI/request to the AA.
2. The AA validates the request against Rahul's approved consent.
3. If valid, the AA forwards the request to the relevant bank (FIP).
4. The bank validates the request.
5. The bank prepares the requested financial information.
6. The bank provides a session ID for tracking the data retrieval process.


What is a session ID?
A session ID is a unique reference for a particular financial information retrieval session.

For example:
FI Request ID: FI-1001
Consent ID:    CONSENT-5001
Session ID:    SESSION-9001


The session ID helps identify which financial data is being prepared and fetched.


## 5. Notification
/FI/Notification
Purpose: Notify the relevant participant that the requested financial information is ready.

After receiving the financial information request:
1. The bank starts preparing the data.
2. The bank completes data preparation.
3. The bank sends a notification to the AA.
4. The AA fetches the financial information from the bank.
5. Once the data is available, the AA sends a notification to SmartLend.
The notification tells SmartLend that the financial information can now be fetched.


## 6. Financial Information Fetch
API: POST /FI/fetch

Purpose:
Retrieve the actual financial information from the AA after receiving the data-ready notification.

What information does the lender send?
The lender sends the relevant financial information request/session reference and the required protocol information.


What happens after the request?
1. SmartLend receives the data-ready notification.
2. SmartLend sends POST /FI/fetch to the AA.
3. The AA identifies the relevant financial information session.
4. The AA returns the requested financial information to SmartLend.
5. SmartLend verifies and decrypts the encrypted information.
6. SmartLend parses the bank transactions.
7. The credit risk engine starts financial analysis.

What does the AA return?
The response contains financial information in the agreed encrypted data format.


Complete API execution sequence
1. POST /Consent
   Lender → AA
   Create consent request. Receive consent handle.
2. Borrower approves consent
   Borrower → AA
   AA generates the signed consent artefact.
3. POST /Consent/Notification
   AA → Lender
   Lender receives a consent status notification.
4. POST /Consent/handle
   Lender → AA
   Check status and obtain consent ID.
5. POST /Consent/fetch
   Lender → AA
   Retrieve the signed consent artefact.
6. POST /FI/request
   Lender → AA
   Request financial information. Receive session reference.
7. POST /FI/Notification
   AA → Lender
   Notify lender that data is ready.
8. POST /FI/fetch
   Lender → AA
   Fetch encrypted financial information.
9. Financial analysis
   SmartLend internal processing
   Decrypt, analyze transactions and generate a lending decision.