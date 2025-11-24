package com.banking.core.service;

import com.banking.core.entity.ChequeTransaction;

public interface IChequeTransactionService {

    /**
     * Register a cheque for clearing
     * 
     * @param chequeNumber    unique cheque number
     * @param issuerIban      issuer account IBAN
     * @param beneficiaryIban beneficiary account IBAN
     * @param amount          cheque amount
     * @return registered cheque transaction
     */
    ChequeTransaction registerCheque(String chequeNumber, String issuerIban,
            String beneficiaryIban, java.math.BigDecimal amount);

    /**
     * Process cheque clearing (batch operation)
     * 
     * @param reference processing reference
     * @return processed cheque transaction
     */
    ChequeTransaction processCheque(String reference);

    /**
     * Get cheque status by reference
     * 
     * @param reference processing reference
     * @return cheque transaction
     */
    ChequeTransaction getChequeStatus(String reference);
}
