package com.banking.core.dto.iso20022.pacs002;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

import java.util.List;

@Data
@JacksonXmlRootElement(localName = "Document", namespace = "urn:iso:std:iso:20022:tech:xsd:pacs.002.001.10")
public class Pacs002Document {

    public static final String NAMESPACE = "urn:iso:std:iso:20022:tech:xsd:pacs.002.001.10";

    @JacksonXmlProperty(localName = "FIToFIPmtStsRpt", namespace = NAMESPACE)
    private FIToFIPaymentStatusReportV10 fiToFIPmtStsRpt;

    @Data
    public static class FIToFIPaymentStatusReportV10 {
        @JacksonXmlProperty(localName = "GrpHdr", namespace = NAMESPACE)
        private GroupHeader91 grpHdr;

        @JacksonXmlProperty(localName = "OrgnlGrpInfAndSts", namespace = NAMESPACE)
        private OriginalGroupHeader17 orgnlGrpInfAndSts;

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "TxInfAndSts", namespace = NAMESPACE)
        private List<PaymentTransaction110> txInfAndSts;
    }

    @Data
    public static class GroupHeader91 {
        @JacksonXmlProperty(localName = "MsgId", namespace = NAMESPACE)
        private String msgId;

        @JacksonXmlProperty(localName = "CreDtTm", namespace = NAMESPACE)
        private String creDtTm;
    }

    @Data
    public static class OriginalGroupHeader17 {
        @JacksonXmlProperty(localName = "OrgnlMsgId", namespace = NAMESPACE)
        private String orgnlMsgId;

        @JacksonXmlProperty(localName = "OrgnlMsgNmId", namespace = NAMESPACE)
        private String orgnlMsgNmId;

        @JacksonXmlProperty(localName = "GrpSts", namespace = NAMESPACE)
        private String grpSts;
    }

    @Data
    public static class PaymentTransaction110 {
        @JacksonXmlProperty(localName = "StsId", namespace = NAMESPACE)
        private String stsId;

        @JacksonXmlProperty(localName = "OrgnlInstrId", namespace = NAMESPACE)
        private String orgnlInstrId;

        @JacksonXmlProperty(localName = "OrgnlEndToEndId", namespace = NAMESPACE)
        private String orgnlEndToEndId;

        @JacksonXmlProperty(localName = "TxSts", namespace = NAMESPACE)
        private String txSts;

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "StsRsnInf", namespace = NAMESPACE)
        private List<StatusReasonInformation12> stsRsnInf;
    }

    @Data
    public static class StatusReasonInformation12 {
        @JacksonXmlProperty(localName = "Rsn", namespace = NAMESPACE)
        private StatusReason6Choice rsn;
    }

    @Data
    public static class StatusReason6Choice {
        @JacksonXmlProperty(localName = "Cd", namespace = NAMESPACE)
        private String cd;
    }
}
