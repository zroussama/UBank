# SOAP Cheque Processing - Usage Guide

## 📋 Overview
This guide demonstrates how to use the SOAP API for cheque transaction processing in UBank.

## 🔌 Connection Details
- **WSDL URL**: `http://localhost:8085/ws/cheques.wsdl`
- **Endpoint**: `http://localhost:8085/ws/cheques`
- **Namespace**: `http://ubank.com/soap/cheques`

## 🧪 Testing with SoapUI

### 1. Setup
1. Download and install [SoapUI](https://www.soapui.org/downloads/soapui/)
2. Create new SOAP project
3. Import WSDL: `http://localhost:8085/ws/cheques.wsdl`

### 2. Operations

#### Operation 1: Register Cheque for Clearing

**Use Case**: Customer deposits a cheque at branch or ATM

**Request Template**:
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:chq="http://ubank.com/soap/cheques">
   <soapenv:Header/>
   <soapenv:Body>
      <chq:ChequeRequest>
         <chq:chequeNumber>CHQ123456</chq:chequeNumber>
         <chq:issuerIban>TN5912345678901234567890</chq:issuerIban>
         <chq:beneficiaryIban>TN5998765432109876543210</chq:beneficiaryIban>
         <chq:amount>1000.00</chq:amount>
      </chq:ChequeRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

**Success Response**:
```xml
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
   <soap:Body>
      <ns2:ChequeResponse xmlns:ns2="http://ubank.com/soap/cheques">
         <ns2:reference>CHQ-2025-000234</ns2:reference>
         <ns2:status>PENDING</ns2:status>
         <ns2:message>Cheque registered successfully for clearing</ns2:message>
         <ns2:expectedClearingDate>2025-11-26T10:30:00+01:00</ns2:expectedClearingDate>
      </ns2:ChequeResponse>
   </soap:Body>
</soap:Envelope>
```

**Error Response**:
```xml
<ns2:ChequeResponse>
   <ns2:reference>ERROR</ns2:reference>
   <ns2:status>REJECTED</ns2:status>
   <ns2:message>Error: Only CURRENT accounts can issue cheques</ns2:message>
</ns2:ChequeResponse>
```

#### Operation 2: Process Cheque Clearing

**Use Case**: Nightly batch job processes pending cheques

**Request Template**:
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:chq="http://ubank.com/soap/cheques">
   <soapenv:Header/>
   <soapenv:Body>
      <chq:ProcessChequeRequest>
         <chq:reference>CHQ-2025-000234</chq:reference>
      </chq:ProcessChequeRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

**Success Response (Accepted)**:
```xml
<ns2:ChequeResponse>
   <ns2:reference>CHQ-2025-000234</ns2:reference>
   <ns2:status>ACCEPTED</ns2:status>
   <ns2:message>Cheque cleared successfully. Funds transferred.</ns2:message>
</ns2:ChequeResponse>
```

**Bounced Response**:
```xml
<ns2:ChequeResponse>
   <ns2:reference>CHQ-2025-000234</ns2:reference>
   <ns2:status>BOUNCED</ns2:status>
   <ns2:message>Cheque bounced: Insufficient funds</ns2:message>
</ns2:ChequeResponse>
```

#### Operation 3: Get Cheque Status

**Use Case**: Customer or admin checks cheque status

**Request Template**:
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:chq="http://ubank.com/soap/cheques">
   <soapenv:Header/>
   <soapenv:Body>
      <chq:ChequeStatusRequest>
         <chq:reference>CHQ-2025-000234</chq:reference>
      </chq:ChequeStatusRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

**Response**:
```xml
<ns2:ChequeStatusResponse>
   <ns2:reference>CHQ-2025-000234</ns2:reference>
   <ns2:chequeNumber>CHQ123456</ns2:chequeNumber>
   <ns2:status>ACCEPTED</ns2:status>
   <ns2:amount>1000.00</ns2:amount>
   <ns2:transactionDate>2025-11-24T10:30:00+01:00</ns2:transactionDate>
</ns2:ChequeStatusResponse>
```

## 📊 Cheque Status Values
- `PENDING` - Registered, awaiting clearing
- `ACCEPTED` - Cleared successfully
- `REJECTED` - Rejected (account issues)
- `BOUNCED` - Bounced (insufficient funds)
- `CLEARED` - Fully processed
- `CANCELLED` - Cancelled by user

## 🔒 Business Rules

### Registration Rules
- ✅ Only CURRENT accounts can issue cheques
- ✅ Credibility score must be ≥ 80
- ✅ Maximum 3 pending cheques per account
- ✅ Account must be ACTIVE

### Clearing Rules
- ✅ Balance must cover cheque amount
- ✅ Account status must be ACTIVE
- ✅ Bounced cheques incur 50 TND penalty
- ✅ 3+ bounced cheques → account frozen

### Clearing Timeline
- **Local cheques**: 2 working days
- **Interbank cheques**: 3-5 working days

## 🧮 Testing Scenarios

### Scenario 1: Successful Cheque Registration
```
1. Register cheque with valid CURRENT account
2. Verify status = PENDING
3. Verify reference format: CHQ-YYYY-XXXXXX
4. Verify expectedClearingDate = today + 2 days
```

### Scenario 2: Rejected Registration (Savings Account)
```
1. Attempt to register with SAVINGS account
2. Expect ERROR response
3. Verify message contains "Only CURRENT accounts"
```

### Scenario 3: Successful Clearing
```
1. Register cheque
2. Process clearing with sufficient balance
3. Verify status = ACCEPTED
4. Verify funds transferred
```

### Scenario 4: Bounced Cheque
```
1. Register cheque
2. Process clearing with insufficient balance
3. Verify status = BOUNCED
4. Verify 50 TND penalty applied
5. Verify reason = "Insufficient funds"
```

## 💻 Java Client Example

```java
// Using Spring WS WebServiceTemplate
WebServiceTemplate template = new WebServiceTemplate();
template.setDefaultUri("http://localhost:8085/ws/cheques");

ChequeRequest request = new ChequeRequest();
request.setChequeNumber("CHQ123456");
request.setIssuerIban("TN5912345678901234567890");
request.setBeneficiaryIban("TN5998765432109876543210");
request.setAmount(new BigDecimal("1000.00"));

ChequeResponse response = (ChequeResponse) template.marshalSendAndReceive(request);
System.out.println("Reference: " + response.getReference());
System.out.println("Status: " + response.getStatus());
```

## 🔄 Batch Processing

The system runs automated batch clearing at **2:00 AM daily** via `ChequeClearingBatchService`.

**Batch Process**:
1. Query all PENDING cheques
2. For each cheque:
   - Validate account status
   - Check balance
   - Process (ACCEPT/BOUNCE/REJECT)
3. Log results

**Manual Trigger** (for testing):
```java
@Autowired
private ChequeClearingBatchService batchService;

batchService.runManualClearing();
```

## 📝 Logging

All SOAP operations are logged:
```
INFO: SOAP: Registering cheque CHQ123456
INFO: Cheque registered with reference: CHQ-2025-000234
INFO: SOAP: Processing cheque CHQ-2025-000234
INFO: Cheque processed successfully: CHQ-2025-000234
```

## 🐛 Troubleshooting

### Issue: WSDL not accessible
**Solution**: Ensure application is running on port 8085

### Issue: "Cheque not found"
**Solution**: Verify reference format and existence

### Issue: "Only CURRENT accounts can issue cheques"
**Solution**: Check account type in database

### Issue: "Too many pending cheques"
**Solution**: Process or cancel existing pending cheques

## 📚 Additional Resources
- XSD Schema: `src/main/resources/xsd/chequeTransaction.xsd`
- Endpoint: `src/main/java/com/banking/core/soap/ChequeTransactionEndpoint.java`
- Service: `src/main/java/com/banking/core/service/impl/ChequeTransactionService.java`
