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

@Service
@Slf4j
public class Iso20022Service {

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

    // Inner classes for XML structure (Simplified pain.001.001.03)
    @Data
    @JacksonXmlRootElement(localName = "Document")
    static class Document {
        @JacksonXmlProperty(localName = "CstmrCdtTrfInitn")
        public CstmrCdtTrfInitn cstmrCdtTrfInitn;
    }

    @Data
    static class CstmrCdtTrfInitn {
        @JacksonXmlProperty(localName = "GrpHdr")
        public GrpHdr grpHdr;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "PmtInf")
        public List<PmtInf> pmtInf;
    }

    @Data
    static class GrpHdr {
        @JacksonXmlProperty(localName = "MsgId")
        public String msgId;
        @JacksonXmlProperty(localName = "CreDtTm")
        public String creDtTm;
        @JacksonXmlProperty(localName = "NbOfTx")
        public int nbOfTx;
        @JacksonXmlProperty(localName = "CtrlSum")
        public BigDecimal ctrlSum;
    }

    @Data
    static class PmtInf {
        @JacksonXmlProperty(localName = "PmtInfId")
        public String pmtInfId;
        @JacksonXmlProperty(localName = "PmtMtd")
        public String pmtMtd;
        @JacksonXmlProperty(localName = "ReqdExctnDt")
        public String reqdExctnDt;
        @JacksonXmlProperty(localName = "Dbtr")
        public Dbtr dbtr;
        @JacksonXmlProperty(localName = "DbtrAcct")
        public DbtrAcct dbtrAcct;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "CdtTrfTxInf")
        public List<CdtTrfTxInf> cdtTrfTxInf;
    }

    @Data
    static class Dbtr {
        @JacksonXmlProperty(localName = "Nm")
        public String nm;
    }

    @Data
    static class DbtrAcct {
        @JacksonXmlProperty(localName = "Id")
        public Id id;
    }

    @Data
    static class Id {
        @JacksonXmlProperty(localName = "IBAN")
        public String iban;
    }

    @Data
    static class CdtTrfTxInf {
        @JacksonXmlProperty(localName = "PmtId")
        public PmtId pmtId;
        @JacksonXmlProperty(localName = "Amt")
        public Amt amt;
        @JacksonXmlProperty(localName = "Cdtr")
        public Cdtr cdtr;
        @JacksonXmlProperty(localName = "CdtrAcct")
        public CdtrAcct cdtrAcct;
    }

    @Data
    static class PmtId {
        @JacksonXmlProperty(localName = "EndToEndId")
        public String endToEndId;
    }

    @Data
    static class Amt {
        @JacksonXmlProperty(localName = "InstdAmt")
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
        @JacksonXmlProperty(localName = "Nm")
        public String nm;
    }

    @Data
    static class CdtrAcct {
        @JacksonXmlProperty(localName = "Id")
        public Id id;
    }

    // Inner classes for camt.053
    @Data
    @JacksonXmlRootElement(localName = "Document")
    static class DocumentCamt {
        @JacksonXmlProperty(localName = "BkToCstmrStmt")
        public BkToCstmrStmt bkToCstmrStmt;
    }

    @Data
    static class BkToCstmrStmt {
        @JacksonXmlProperty(localName = "GrpHdr")
        public GrpHdr grpHdr;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Stmt")
        public List<Stmt> stmt;
    }

    @Data
    static class Stmt {
        @JacksonXmlProperty(localName = "Id")
        public String id;
        @JacksonXmlProperty(localName = "CreDtTm")
        public String creDtTm;
        @JacksonXmlProperty(localName = "Acct")
        public Acct acct;
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "Bal")
        public List<Bal> bal;
    }

    @Data
    static class Acct {
        @JacksonXmlProperty(localName = "Id")
        public Id id;
        @JacksonXmlProperty(localName = "Ccy")
        public String ccy;
    }

    @Data
    static class Bal {
        @JacksonXmlProperty(localName = "Tp")
        public Tp tp;
        @JacksonXmlProperty(localName = "Amt")
        public AmtCamt amt;
        @JacksonXmlProperty(localName = "Dt")
        public Dt dt;
    }

    @Data
    static class Tp {
        @JacksonXmlProperty(localName = "CdOrPrtry")
        public CdOrPrtry cdOrPrtry;
    }

    @Data
    static class CdOrPrtry {
        @JacksonXmlProperty(localName = "Cd")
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
        @JacksonXmlProperty(localName = "Dt")
        public String dt;
    }
}
