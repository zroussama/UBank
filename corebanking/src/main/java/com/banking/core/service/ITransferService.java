package com.banking.core.service;

import com.banking.core.entity.InterbankTransfer;

import java.math.BigDecimal;
import java.util.List;

public interface ITransferService {

    /**
     * Execute same-bank transfer
     * 
     * @param fromIban  source account IBAN
     * @param toIban    destination account IBAN
     * @param amount    transfer amount
     * @param reference transfer reference/description
     */
    void transferSameBank(String fromIban, String toIban, BigDecimal amount, String reference);

    /**
     * Execute interbank transfer
     * 
     * @param fromIban    source account IBAN
     * @param toIban      destination account IBAN
     * @param toBankCode  destination bank SWIFT/BIC code
     * @param amount      transfer amount
     * @param currency    transfer currency
     * @param description transfer description
     * @return created interbank transfer record
     */
    InterbankTransfer transferInterbank(String fromIban, String toIban, String toBankCode,
            BigDecimal amount, String currency, String description, String mfaCode);

    /**
     * Get transfer history for an account
     * 
     * @param iban account IBAN
     * @return list of transfers
     */
    List<InterbankTransfer> getTransferHistory(String iban);

    /**
     * Get transfer by reference number
     * 
     * @param referenceNumber transfer reference number
     * @return interbank transfer
     */
    InterbankTransfer getTransferByReference(String referenceNumber);
}
