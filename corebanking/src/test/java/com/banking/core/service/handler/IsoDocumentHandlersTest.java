package com.banking.core.service.handler;

import com.banking.core.dto.iso20022.camt054.Camt054Document;
import com.banking.core.dto.iso20022.pacs002.Pacs002Document;
import com.banking.core.dto.iso20022.pacs008.Pacs008Document;
import com.banking.core.entity.Account;
import com.banking.core.entity.InterbankTransfer;
import com.banking.core.entity.Transaction;
import com.banking.core.entity.TransferStatus;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.InterbankTransferRepository;
import com.banking.core.repository.TransactionRepository;
import com.banking.core.service.impl.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IsoDocumentHandlersTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private InterbankTransferRepository interbankTransferRepository;

    @Mock
    private AuditService auditService;

    private IsoSettlementService settlementService;
    private IsoDocumentHandlerFactory handlerFactory;

    @BeforeEach
    void setUp() {
        settlementService = new IsoSettlementService(accountRepository, transactionRepository, auditService);
        handlerFactory = new IsoDocumentHandlerFactory(List.of(
                new Pacs008DocumentHandler(settlementService),
                new Pacs002DocumentHandler(interbankTransferRepository, settlementService),
                new Camt054DocumentHandler(settlementService, interbankTransferRepository)));
    }

    @Test
    void dispatchPacs008_CreditsInternalAccountAndSavesTransaction() {
        Account creditor = Account.builder()
                .id(10L)
                .iban("TN5911111111111111111111")
                .balance(new BigDecimal("500.00"))
                .build();

        when(transactionRepository.existsByReference("ISO20022:PACS008:TX-001")).thenReturn(false);
        when(accountRepository.findByIban("TN5911111111111111111111")).thenReturn(Optional.of(creditor));

        Pacs008Document doc = buildPacs008("TX-001", "TN5911111111111111111111", new BigDecimal("250.00"));
        handlerFactory.dispatch("pacs.008", doc);

        assertEquals(new BigDecimal("750.00"), creditor.getBalance());
        verify(accountRepository).save(creditor);
        verify(transactionRepository).save(any(Transaction.class));
        verify(auditService).log(eq("ISO20022_INCOMING_PAYMENT"), eq("Account"), eq("10"), anyString(), anyString(), eq("SUCCESS"));
    }

    @Test
    void dispatchPacs002_UpdatesInterbankTransferStatus() {
        InterbankTransfer transfer = InterbankTransfer.builder()
                .id(7L)
                .referenceNumber("E2E-001")
                .status(TransferStatus.PENDING)
                .build();

        when(interbankTransferRepository.findByReferenceNumber("E2E-001")).thenReturn(Optional.of(transfer));

        Pacs002Document doc = new Pacs002Document();
        var body = new Pacs002Document.FIToFIPaymentStatusReportV10();
        var tx = new Pacs002Document.PaymentTransaction110();
        tx.setOrgnlEndToEndId("E2E-001");
        tx.setTxSts("ACCP");
        body.setTxInfAndSts(List.of(tx));
        doc.setFiToFIPmtStsRpt(body);

        handlerFactory.dispatch("pacs.002", doc);

        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
        assertNotNull(transfer.getCompletedAt());
        verify(interbankTransferRepository).save(transfer);
    }

    @Test
    void dispatchCamt054_SettlesBookedEntryAndReconcilesPendingTransfer() {
        Account account = Account.builder()
                .id(5L)
                .iban("TN5922222222222222222222")
                .balance(new BigDecimal("100.00"))
                .build();
        InterbankTransfer transfer = InterbankTransfer.builder()
                .id(8L)
                .referenceNumber("E2E-RECON")
                .status(TransferStatus.PENDING)
                .build();

        when(transactionRepository.existsByReference("ISO20022:CAMT054:REF-1")).thenReturn(false);
        when(accountRepository.findByIban("TN5922222222222222222222")).thenReturn(Optional.of(account));
        when(interbankTransferRepository.findByReferenceNumber("E2E-RECON")).thenReturn(Optional.of(transfer));

        Camt054Document doc = buildCamt054("TN5922222222222222222222", "REF-1", "E2E-RECON", new BigDecimal("50.00"));
        handlerFactory.dispatch("camt.054", doc);

        assertEquals(new BigDecimal("150.00"), account.getBalance());
        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
        verify(transactionRepository).save(any(Transaction.class));
        verify(interbankTransferRepository).save(transfer);
    }

    private Pacs008Document buildPacs008(String txId, String creditorIban, BigDecimal amount) {
        Pacs008Document doc = new Pacs008Document();
        var body = new Pacs008Document.FIToFICustomerCreditTransferV08();
        var tx = new Pacs008Document.CreditTransferTransaction39();

        var pmtId = new Pacs008Document.PaymentIdentification7();
        pmtId.setTxId(txId);
        tx.setPmtId(pmtId);

        var amt = new Pacs008Document.ActiveCurrencyAndAmount();
        amt.setValue(amount);
        amt.setCcy("EUR");
        tx.setIntrBkSttlmAmt(amt);

        var idChoice = new Pacs008Document.AccountIdentification4Choice();
        idChoice.setIban(creditorIban);
        var cdtrAcct = new Pacs008Document.CashAccount38();
        cdtrAcct.setId(idChoice);
        tx.setCdtrAcct(cdtrAcct);

        body.setCdtTrfTxInf(List.of(tx));
        doc.setFiToFICstmrCdtTrf(body);
        return doc;
    }

    private Camt054Document buildCamt054(String iban, String ntryRef, String endToEndId, BigDecimal amount) {
        Camt054Document doc = new Camt054Document();
        var body = new Camt054Document.BankToCustomerDebitCreditNotificationV08();
        var ntf = new Camt054Document.AccountNotification17();
        var idChoice = new Camt054Document.AccountIdentification4Choice();
        idChoice.setIban(iban);
        var acct = new Camt054Document.CashAccount39();
        acct.setId(idChoice);
        ntf.setAcct(acct);

        var entry = new Camt054Document.ReportEntry10();
        entry.setNtryRef(ntryRef);
        entry.setCdtDbtInd("CRDT");
        entry.setSts("BOOK");
        var amt = new Camt054Document.ActiveOrHistoricCurrencyAndAmount();
        amt.setValue(amount);
        amt.setCcy("EUR");
        entry.setAmt(amt);

        var refs = new Camt054Document.TransactionReferences6();
        refs.setEndToEndId(endToEndId);
        var txDtls = new Camt054Document.EntryTransaction10();
        txDtls.setRefs(refs);
        var ntryDtls = new Camt054Document.EntryDetails9();
        ntryDtls.setTxDtls(List.of(txDtls));
        entry.setNtryDtls(List.of(ntryDtls));

        ntf.setNtry(List.of(entry));
        body.setNtfctn(List.of(ntf));
        doc.setBkToCstmrDbtCdtNtfctn(body);
        return doc;
    }
}
