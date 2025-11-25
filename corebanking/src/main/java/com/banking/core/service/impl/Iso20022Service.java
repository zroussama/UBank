package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.InterbankTransfer;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.StringReader;
import java.net.URL;

@Service
@Slf4j
public class Iso20022Service {

    private static final String NAMESPACE_PAIN001 = "urn:iso:std:iso:20022:tech:xsd:pain.001.001.03";
    private static final String NAMESPACE_PAIN002 = "urn:iso:std:iso:20022:tech:xsd:pain.002.001.03";
    private static final String NAMESPACE_CAMT053 = "urn:iso:std:iso:20022:tech:xsd:camt.053.001.02";

    private final XmlMapper xmlMapper;

    public Iso20022Service() {
        this.xmlMapper = new XmlMapper();
        this.xmlMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    public String generatePain001(InterbankTransfer transfer, Account debtorAccount) {
        try {
            Document doc = new Document();
            CstmrCdtTrfInitn init = new CstmrCdtTrfInitn();

            // Group Header
            GrpHdr grpHdr = new GrpHdr();
            grpHdr.msgId = "MSG-" + UUID.randomUUID().toString().substring(0, 8);
            grpHdr.creDtTm = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
            grpHdr.nbOfTx = 1;
            grpHdr.ctrlSum = transfer.getAmount();
            init.grpHdr = grpHdr;

            // Payment Information
            PmtInf pmtInf = new PmtInf();
            pmtInf.pmtInfId = "PMT-" + transfer.getReferenceNumber();
            pmtInf.pmtMtd = "TRF"; // Transfer
            pmtInf.reqdExctnDt = LocalDateTime.now().toLocalDate().toString();

            // Debtor
            Dbtr dbtr = new Dbtr();
            dbtr.nm = debtorAccount.getCustomer().getFirstName() + " " + debtorAccount.getCustomer().getLastName();
            pmtInf.dbtr = dbtr;

            // Debtor Account
            DbtrAcct dbtrAcct = new DbtrAcct();
            Id id = new Id();
            id.iban = transfer.getFromIban();
            dbtrAcct.id = id;
            pmtInf.dbtrAcct = dbtrAcct;

            // Credit Transfer Transaction Information
            CdtTrfTxInf txInf = new CdtTrfTxInf();
            PmtId pmtId = new PmtId();
            pmtId.endToEndId = transfer.getReferenceNumber();
            txInf.pmtId = pmtId;

            Amt amt = new Amt();
            amt.instdAmt = new InstdAmt();
            amt.instdAmt.value = transfer.getAmount();
            amt.instdAmt.ccy = transfer.getCurrency();
            txInf.amt = amt;

            // Creditor
            Cdtr cdtr = new Cdtr();
            cdtr.nm = "Beneficiary"; // In real app, would need beneficiary name
            txInf.cdtr = cdtr;

            // Creditor Account
            CdtrAcct cdtrAcct = new CdtrAcct();
            Id cdtrId = new Id();
            cdtrId.iban = transfer.getToIban();
            cdtrAcct.id = cdtrId;
            txInf.cdtrAcct = cdtrAcct;

            pmtInf.cdtTrfTxInf = List.of(txInf);
            init.pmtInf = List.of(pmtInf);
            doc.cstmrCdtTrfInitn = init;

            return xmlMapper.writeValueAsString(doc);
        } catch (Exception e) {
            log.error("Error generating pain.001", e);
            throw new RuntimeException("Error generating ISO 20022 message", e);
        }
    }

    public String generateCamt053(Account account, List<InterbankTransfer> transfers) {
        try {
            DocumentCamt doc = new DocumentCamt();
            BkToCstmrStmt stmt = new BkToCstmrStmt();

            // Group Header
            GrpHdr grpHdr = new GrpHdr();
            grpHdr.msgId = "MSG-" + UUID.randomUUID().toString().substring(0, 8);
            grpHdr.creDtTm = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
            stmt.grpHdr = grpHdr;

            // Statement
            Stmt statement = new Stmt();
            statement.id = "STMT-" + UUID.randomUUID().toString().substring(0, 8);
            statement.creDtTm = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);

            // Account
            Acct acct = new Acct();
            Id id = new Id();
            id.iban = account.getIban();
            acct.id = id;
            acct.ccy = account.getCurrency();
            statement.acct = acct;

            // Balance
            Bal bal = new Bal();
            bal.tp = new Tp();
            bal.tp.cdOrPrtry = new CdOrPrtry();
            bal.tp.cdOrPrtry.cd = "CLBD"; // Closing Balance
            bal.amt = new AmtCamt();
            bal.amt.value = account.getBalance();
            bal.amt.ccy = account.getCurrency();
            bal.dt = new Dt();
            bal.dt.dt = LocalDateTime.now().toLocalDate().toString();
            statement.bal = List.of(bal);

            // Entries
            // For brevity, not mapping all transfers, just structure

            stmt.stmt = List.of(statement);
            doc.bkToCstmrStmt = stmt;

            return xmlMapper.writeValueAsString(doc);
        } catch (Exception e) {
            log.error("Error generating camt.053", e);
            throw new RuntimeException("Error generating ISO 20022 message", e);
        }
    }

    public String generatePain002(String originalMsgId, String status, String reason) {
        try {
            DocumentPain002 doc = new DocumentPain002();
            CstmrPmtStsRpt rpt = new CstmrPmtStsRpt();

            // Group Header
            GrpHdrPain002 grpHdr = new GrpHdrPain002();
            grpHdr.msgId = "MSG-" + UUID.randomUUID().toString().substring(0, 8);
            grpHdr.creDtTm = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
            grpHdr.initgPty = new InitgPty();
            grpHdr.initgPty.nm = "UBank Core System";
            rpt.grpHdr = grpHdr;

            // Original Group Information
            OrgnlGrpInfAndSts orgnlGrp = new OrgnlGrpInfAndSts();
            orgnlGrp.orgnlMsgId = originalMsgId;
            orgnlGrp.orgnlMsgNmId = "pain.001.001.03";
            orgnlGrp.grpSts = status;
            rpt.orgnlGrpInfAndSts = orgnlGrp;

            // Transaction Information
            TxInfAndSts txInf = new TxInfAndSts();
            txInf.txSts = status;
            StsRsnInf stsRsn = new StsRsnInf();
            stsRsn.rsn = new Rsn();
            stsRsn.rsn.cd = reason;
            txInf.stsRsnInf = List.of(stsRsn);
            rpt.txInfAndSts = List.of(txInf);

            doc.cstmrPmtStsRpt = rpt;

            return xmlMapper.writeValueAsString(doc);
        } catch (Exception e) {
            log.error("Error generating pain.002", e);
            throw new RuntimeException("Error generating ISO 20022 message", e);
        }
    }

    public void validateXml(String xml, String schemaName) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            URL schemaUrl = getClass().getResource("/xsd/" + schemaName);
            if (schemaUrl == null) {
                throw new RuntimeException("Schema not found: " + schemaName);
            }
            Schema schema = factory.newSchema(schemaUrl);
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(new StringReader(xml)));
        } catch (Exception e) {
            log.error("XML Validation failed", e);
            throw new RuntimeException("XML Validation failed: " + e.getMessage(), e);
        }
    }

    // Inner classes for XML structure (Simplified pain.001.001.03)
    @Data
    @JacksonXmlRootElement(localName = "Document", namespace = NAMESPACE_PAIN001)
    static class Document {
        @JacksonXmlProperty(localName = "CstmrCdtTrfInitn", namespace = NAMESPACE_PAIN001)
        public CstmrCdtTrfInitn cstmrCdtTrfInitn;
    }

    @Data
    static class CstmrCdtTrfInitn {
        @JacksonXmlProperty(localName = "GrpHdr", namespace = NAMESPACE_PAIN001)
        public GrpHdr grpHdr;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "PmtInf", namespace = NAMESPACE_PAIN001)
        public List<PmtInf> pmtInf;
    }

    @Data
    static class GrpHdr {
        @JacksonXmlProperty(localName = "MsgId", namespace = NAMESPACE_PAIN001)
        public String msgId;
        @JacksonXmlProperty(localName = "CreDtTm", namespace = NAMESPACE_PAIN001)
        public String creDtTm;
        @JacksonXmlProperty(localName = "NbOfTx", namespace = NAMESPACE_PAIN001)
        public int nbOfTx;
        @JacksonXmlProperty(localName = "CtrlSum", namespace = NAMESPACE_PAIN001)
        public BigDecimal ctrlSum;
    }

    @Data
    static class PmtInf {
        @JacksonXmlProperty(localName = "PmtInfId", namespace = NAMESPACE_PAIN001)
        public String pmtInfId;
        @JacksonXmlProperty(localName = "PmtMtd", namespace = NAMESPACE_PAIN001)
        public String pmtMtd;
        @JacksonXmlProperty(localName = "ReqdExctnDt", namespace = NAMESPACE_PAIN001)
        public String reqdExctnDt;
        @JacksonXmlProperty(localName = "Dbtr", namespace = NAMESPACE_PAIN001)
        public Dbtr dbtr;
        @JacksonXmlProperty(localName = "DbtrAcct", namespace = NAMESPACE_PAIN001)
        public DbtrAcct dbtrAcct;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "CdtTrfTxInf", namespace = NAMESPACE_PAIN001)
        public List<CdtTrfTxInf> cdtTrfTxInf;
    }

    @Data
    static class Dbtr {
        @JacksonXmlProperty(localName = "Nm", namespace = NAMESPACE_PAIN001)
        public String nm;
    }

    @Data
    static class DbtrAcct {
        @JacksonXmlProperty(localName = "Id", namespace = NAMESPACE_PAIN001)
        public Id id;
    }

    @Data
    static class Id {
        @JacksonXmlProperty(localName = "IBAN", namespace = NAMESPACE_PAIN001)
        public String iban;
    }

    @Data
    static class CdtTrfTxInf {
        @JacksonXmlProperty(localName = "PmtId", namespace = NAMESPACE_PAIN001)
        public PmtId pmtId;
        @JacksonXmlProperty(localName = "Amt", namespace = NAMESPACE_PAIN001)
        public Amt amt;
        @JacksonXmlProperty(localName = "Cdtr", namespace = NAMESPACE_PAIN001)
        public Cdtr cdtr;
        @JacksonXmlProperty(localName = "CdtrAcct", namespace = NAMESPACE_PAIN001)
        public CdtrAcct cdtrAcct;
    }

    @Data
    static class PmtId {
        @JacksonXmlProperty(localName = "EndToEndId", namespace = NAMESPACE_PAIN001)
        public String endToEndId;
    }

    @Data
    static class Amt {
        @JacksonXmlProperty(localName = "InstdAmt", namespace = NAMESPACE_PAIN001)
        public InstdAmt instdAmt;
    }

    @Data
    static class InstdAmt {
        @JacksonXmlProperty(isAttribute = true)
        public String ccy;
        @JacksonXmlText
        public BigDecimal value;
    }

    @Data
    static class Cdtr {
        @JacksonXmlProperty(localName = "Nm", namespace = NAMESPACE_PAIN001)
        public String nm;
    }

    @Data
    static class CdtrAcct {
        @JacksonXmlProperty(localName = "Id", namespace = NAMESPACE_PAIN001)
        public Id id;
    }

    // Inner classes for camt.053
    @Data
    @JacksonXmlRootElement(localName = "Document", namespace = NAMESPACE_CAMT053)
    static class DocumentCamt {
        @JacksonXmlProperty(localName = "BkToCstmrStmt", namespace = NAMESPACE_CAMT053)
        public BkToCstmrStmt bkToCstmrStmt;
    }

    @Data
    static class BkToCstmrStmt {
        @JacksonXmlProperty(localName = "GrpHdr", namespace = NAMESPACE_CAMT053)
        public GrpHdr grpHdr;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Stmt", namespace = NAMESPACE_CAMT053)
        public List<Stmt> stmt;
    }

    @Data
    static class Stmt {
        @JacksonXmlProperty(localName = "Id", namespace = NAMESPACE_CAMT053)
        public String id;
        @JacksonXmlProperty(localName = "CreDtTm", namespace = NAMESPACE_CAMT053)
        public String creDtTm;
        @JacksonXmlProperty(localName = "Acct", namespace = NAMESPACE_CAMT053)
        public Acct acct;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Bal", namespace = NAMESPACE_CAMT053)
        public List<Bal> bal;
    }

    @Data
    static class Acct {
        @JacksonXmlProperty(localName = "Id", namespace = NAMESPACE_CAMT053)
        public Id id;
        @JacksonXmlProperty(localName = "Ccy", namespace = NAMESPACE_CAMT053)
        public String ccy;
    }

    @Data
    static class Bal {
        @JacksonXmlProperty(localName = "Tp", namespace = NAMESPACE_CAMT053)
        public Tp tp;
        @JacksonXmlProperty(localName = "Amt", namespace = NAMESPACE_CAMT053)
        public AmtCamt amt;
        @JacksonXmlProperty(localName = "Dt", namespace = NAMESPACE_CAMT053)
        public Dt dt;
    }

    @Data
    static class Tp {
        @JacksonXmlProperty(localName = "CdOrPrtry", namespace = NAMESPACE_CAMT053)
        public CdOrPrtry cdOrPrtry;
    }

    @Data
    static class CdOrPrtry {
        @JacksonXmlProperty(localName = "Cd", namespace = NAMESPACE_CAMT053)
        public String cd;
    }

    @Data
    static class AmtCamt {
        @JacksonXmlProperty(isAttribute = true)
        public String ccy;
        @JacksonXmlText
        public BigDecimal value;
    }

    @Data
    static class Dt {
        @JacksonXmlProperty(localName = "Dt", namespace = NAMESPACE_CAMT053)
        public String dt;
    }

    // Inner classes for pain.002
    @Data
    @JacksonXmlRootElement(localName = "Document", namespace = NAMESPACE_PAIN002)
    static class DocumentPain002 {
        @JacksonXmlProperty(localName = "CstmrPmtStsRpt", namespace = NAMESPACE_PAIN002)
        public CstmrPmtStsRpt cstmrPmtStsRpt;
    }

    @Data
    static class CstmrPmtStsRpt {
        @JacksonXmlProperty(localName = "GrpHdr", namespace = NAMESPACE_PAIN002)
        public GrpHdrPain002 grpHdr;
        @JacksonXmlProperty(localName = "OrgnlGrpInfAndSts", namespace = NAMESPACE_PAIN002)
        public OrgnlGrpInfAndSts orgnlGrpInfAndSts;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "TxInfAndSts", namespace = NAMESPACE_PAIN002)
        public List<TxInfAndSts> txInfAndSts;
    }

    @Data
    static class GrpHdrPain002 {
        @JacksonXmlProperty(localName = "MsgId", namespace = NAMESPACE_PAIN002)
        public String msgId;
        @JacksonXmlProperty(localName = "CreDtTm", namespace = NAMESPACE_PAIN002)
        public String creDtTm;
        @JacksonXmlProperty(localName = "InitgPty", namespace = NAMESPACE_PAIN002)
        public InitgPty initgPty;
    }

    @Data
    static class InitgPty {
        @JacksonXmlProperty(localName = "Nm", namespace = NAMESPACE_PAIN002)
        public String nm;
    }

    @Data
    static class OrgnlGrpInfAndSts {
        @JacksonXmlProperty(localName = "OrgnlMsgId", namespace = NAMESPACE_PAIN002)
        public String orgnlMsgId;
        @JacksonXmlProperty(localName = "OrgnlMsgNmId", namespace = NAMESPACE_PAIN002)
        public String orgnlMsgNmId;
        @JacksonXmlProperty(localName = "GrpSts", namespace = NAMESPACE_PAIN002)
        public String grpSts;
    }

    @Data
    static class TxInfAndSts {
        @JacksonXmlProperty(localName = "TxSts", namespace = NAMESPACE_PAIN002)
        public String txSts;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "StsRsnInf", namespace = NAMESPACE_PAIN002)
        public List<StsRsnInf> stsRsnInf;
    }

    @Data
    static class StsRsnInf {
        @JacksonXmlProperty(localName = "Rsn", namespace = NAMESPACE_PAIN002)
        public Rsn rsn;
    }

    @Data
    static class Rsn {
        @JacksonXmlProperty(localName = "Cd", namespace = NAMESPACE_PAIN002)
        public String cd;
    }
}
