package com.banking.core.dto.iso20022.pacs008;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JacksonXmlRootElement(localName = "Document", namespace = "urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08")
public class Pacs008Document {

    public static final String NAMESPACE = "urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08";

    @JacksonXmlProperty(localName = "FIToFICstmrCdtTrf", namespace = NAMESPACE)
    private FIToFICustomerCreditTransferV08 fiToFICstmrCdtTrf;

    @Data
    public static class FIToFICustomerCreditTransferV08 {
        @JacksonXmlProperty(localName = "GrpHdr", namespace = NAMESPACE)
        private GroupHeader93 grpHdr;

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "CdtTrfTxInf", namespace = NAMESPACE)
        private List<CreditTransferTransaction39> cdtTrfTxInf;
    }

    @Data
    public static class GroupHeader93 {
        @JacksonXmlProperty(localName = "MsgId", namespace = NAMESPACE)
        private String msgId;

        @JacksonXmlProperty(localName = "CreDtTm", namespace = NAMESPACE)
        private String creDtTm;

        @JacksonXmlProperty(localName = "NbOfTx", namespace = NAMESPACE)
        private String nbOfTx;

        @JacksonXmlProperty(localName = "SttlmInf", namespace = NAMESPACE)
        private SettlementInstruction7 sttlmInf;
    }

    @Data
    public static class SettlementInstruction7 {
        @JacksonXmlProperty(localName = "SttlmMtd", namespace = NAMESPACE)
        private String sttlmMtd;
    }

    @Data
    public static class CreditTransferTransaction39 {
        @JacksonXmlProperty(localName = "PmtId", namespace = NAMESPACE)
        private PaymentIdentification7 pmtId;

        @JacksonXmlProperty(localName = "IntrBkSttlmAmt", namespace = NAMESPACE)
        private ActiveCurrencyAndAmount intrBkSttlmAmt;

        @JacksonXmlProperty(localName = "ChrgBr", namespace = NAMESPACE)
        private String chrgBr;

        @JacksonXmlProperty(localName = "Dbtr", namespace = NAMESPACE)
        private PartyIdentification135 dbtr;

        @JacksonXmlProperty(localName = "DbtrAcct", namespace = NAMESPACE)
        private CashAccount38 dbtrAcct;

        @JacksonXmlProperty(localName = "DbtrAgt", namespace = NAMESPACE)
        private BranchAndFinancialInstitutionIdentification6 dbtrAgt;

        @JacksonXmlProperty(localName = "CdtrAgt", namespace = NAMESPACE)
        private BranchAndFinancialInstitutionIdentification6 cdtrAgt;

        @JacksonXmlProperty(localName = "Cdtr", namespace = NAMESPACE)
        private PartyIdentification135 cdtr;

        @JacksonXmlProperty(localName = "CdtrAcct", namespace = NAMESPACE)
        private CashAccount38 cdtrAcct;
    }

    @Data
    public static class PaymentIdentification7 {
        @JacksonXmlProperty(localName = "InstrId", namespace = NAMESPACE)
        private String instrId;

        @JacksonXmlProperty(localName = "EndToEndId", namespace = NAMESPACE)
        private String endToEndId;

        @JacksonXmlProperty(localName = "TxId", namespace = NAMESPACE)
        private String txId;
    }

    @Data
    public static class ActiveCurrencyAndAmount {
        @JacksonXmlText
        private BigDecimal value;

        @JacksonXmlProperty(isAttribute = true, localName = "Ccy")
        private String ccy;
    }

    @Data
    public static class PartyIdentification135 {
        @JacksonXmlProperty(localName = "Nm", namespace = NAMESPACE)
        private String nm;

        @JacksonXmlProperty(localName = "PstlAdr", namespace = NAMESPACE)
        private PostalAddress24 pstlAdr;
    }

    @Data
    public static class PostalAddress24 {
        @JacksonXmlProperty(localName = "Ctry", namespace = NAMESPACE)
        private String ctry;

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Line", namespace = NAMESPACE)
        private List<String> line;
    }

    @Data
    public static class CashAccount38 {
        @JacksonXmlProperty(localName = "Id", namespace = NAMESPACE)
        private AccountIdentification4Choice id;
    }

    @Data
    public static class AccountIdentification4Choice {
        @JacksonXmlProperty(localName = "IBAN", namespace = NAMESPACE)
        private String iban;
    }

    @Data
    public static class BranchAndFinancialInstitutionIdentification6 {
        @JacksonXmlProperty(localName = "FinInstnId", namespace = NAMESPACE)
        private FinancialInstitutionIdentification18 finInstnId;
    }

    @Data
    public static class FinancialInstitutionIdentification18 {
        @JacksonXmlProperty(localName = "BICFI", namespace = NAMESPACE)
        private String bicfi;
    }
}
