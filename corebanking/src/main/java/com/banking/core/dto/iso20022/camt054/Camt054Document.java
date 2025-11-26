package com.banking.core.dto.iso20022.camt054;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JacksonXmlRootElement(localName = "Document", namespace = "urn:iso:std:iso:20022:tech:xsd:camt.054.001.08")
public class Camt054Document {

    public static final String NAMESPACE = "urn:iso:std:iso:20022:tech:xsd:camt.054.001.08";

    @JacksonXmlProperty(localName = "BkToCstmrDbtCdtNtfctn", namespace = NAMESPACE)
    private BankToCustomerDebitCreditNotificationV08 bkToCstmrDbtCdtNtfctn;

    @Data
    public static class BankToCustomerDebitCreditNotificationV08 {
        @JacksonXmlProperty(localName = "GrpHdr", namespace = NAMESPACE)
        private GroupHeader81 grpHdr;

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Ntfctn", namespace = NAMESPACE)
        private List<AccountNotification17> ntfctn;
    }

    @Data
    public static class GroupHeader81 {
        @JacksonXmlProperty(localName = "MsgId", namespace = NAMESPACE)
        private String msgId;

        @JacksonXmlProperty(localName = "CreDtTm", namespace = NAMESPACE)
        private String creDtTm;
    }

    @Data
    public static class AccountNotification17 {
        @JacksonXmlProperty(localName = "Id", namespace = NAMESPACE)
        private String id;

        @JacksonXmlProperty(localName = "Acct", namespace = NAMESPACE)
        private CashAccount39 acct;

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Ntry", namespace = NAMESPACE)
        private List<ReportEntry10> ntry;
    }

    @Data
    public static class CashAccount39 {
        @JacksonXmlProperty(localName = "Id", namespace = NAMESPACE)
        private AccountIdentification4Choice id;
    }

    @Data
    public static class AccountIdentification4Choice {
        @JacksonXmlProperty(localName = "IBAN", namespace = NAMESPACE)
        private String iban;
    }

    @Data
    public static class ReportEntry10 {
        @JacksonXmlProperty(localName = "NtryRef", namespace = NAMESPACE)
        private String ntryRef;

        @JacksonXmlProperty(localName = "Amt", namespace = NAMESPACE)
        private ActiveOrHistoricCurrencyAndAmount amt;

        @JacksonXmlProperty(localName = "CdtDbtInd", namespace = NAMESPACE)
        private String cdtDbtInd;

        @JacksonXmlProperty(localName = "Sts", namespace = NAMESPACE)
        private String sts;

        @JacksonXmlProperty(localName = "BookgDt", namespace = NAMESPACE)
        private DateAndDateTime2Choice bookgDt;

        @JacksonXmlProperty(localName = "ValDt", namespace = NAMESPACE)
        private DateAndDateTime2Choice valDt;

        @JacksonXmlProperty(localName = "BkTxCd", namespace = NAMESPACE)
        private BankTransactionCodeStructure4 bkTxCd;

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "NtryDtls", namespace = NAMESPACE)
        private List<EntryDetails9> ntryDtls;
    }

    @Data
    public static class ActiveOrHistoricCurrencyAndAmount {
        @JacksonXmlText
        private BigDecimal value;

        @JacksonXmlProperty(isAttribute = true, localName = "Ccy")
        private String ccy;
    }

    @Data
    public static class DateAndDateTime2Choice {
        @JacksonXmlProperty(localName = "Dt", namespace = NAMESPACE)
        private String dt;

        @JacksonXmlProperty(localName = "DtTm", namespace = NAMESPACE)
        private String dtTm;
    }

    @Data
    public static class BankTransactionCodeStructure4 {
        @JacksonXmlProperty(localName = "Domn", namespace = NAMESPACE)
        private BankTransactionCodeStructure5 domn;

        @JacksonXmlProperty(localName = "Prtry", namespace = NAMESPACE)
        private ProprietaryBankTransactionCodeStructure1 prtry;
    }

    @Data
    public static class BankTransactionCodeStructure5 {
        @JacksonXmlProperty(localName = "Cd", namespace = NAMESPACE)
        private String cd;

        @JacksonXmlProperty(localName = "Fmly", namespace = NAMESPACE)
        private BankTransactionCodeStructure6 fmly;
    }

    @Data
    public static class BankTransactionCodeStructure6 {
        @JacksonXmlProperty(localName = "Cd", namespace = NAMESPACE)
        private String cd;

        @JacksonXmlProperty(localName = "SubFmlyCd", namespace = NAMESPACE)
        private String subFmlyCd;
    }

    @Data
    public static class ProprietaryBankTransactionCodeStructure1 {
        @JacksonXmlProperty(localName = "Cd", namespace = NAMESPACE)
        private String cd;
    }

    @Data
    public static class EntryDetails9 {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "TxDtls", namespace = NAMESPACE)
        private List<EntryTransaction10> txDtls;
    }

    @Data
    public static class EntryTransaction10 {
        @JacksonXmlProperty(localName = "Refs", namespace = NAMESPACE)
        private TransactionReferences6 refs;

        @JacksonXmlProperty(localName = "RltdPties", namespace = NAMESPACE)
        private TransactionParties6 rltdPties;

        @JacksonXmlProperty(localName = "RmtInf", namespace = NAMESPACE)
        private RemittanceInformation16 rmtInf;
    }

    @Data
    public static class TransactionReferences6 {
        @JacksonXmlProperty(localName = "EndToEndId", namespace = NAMESPACE)
        private String endToEndId;

        @JacksonXmlProperty(localName = "InstrId", namespace = NAMESPACE)
        private String instrId;
    }

    @Data
    public static class TransactionParties6 {
        @JacksonXmlProperty(localName = "Dbtr", namespace = NAMESPACE)
        private PartyIdentification135 dbtr;

        @JacksonXmlProperty(localName = "Cdtr", namespace = NAMESPACE)
        private PartyIdentification135 cdtr;
    }

    @Data
    public static class PartyIdentification135 {
        @JacksonXmlProperty(localName = "Nm", namespace = NAMESPACE)
        private String nm;
    }

    @Data
    public static class RemittanceInformation16 {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Ustrd", namespace = NAMESPACE)
        private List<String> ustrd;
    }
}
