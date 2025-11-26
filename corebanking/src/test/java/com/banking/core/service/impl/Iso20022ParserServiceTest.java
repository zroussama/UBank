package com.banking.core.service.impl;

import com.banking.core.dto.iso20022.pacs008.Pacs008Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class Iso20022ParserServiceTest {

    private final Iso20022ParserService parserService = new Iso20022ParserService();

    @Test
    @DisplayName("Parse valid pacs.008 - returns document")
    void parsePacs008_ValidXml_ReturnsDocument() throws IOException {
        String xml = Files.readString(Paths.get("src/test/resources/pacs008_valid.xml"));

        Pacs008Document doc = parserService.parsePacs008(xml);

        assertNotNull(doc);
        assertNotNull(doc.getFiToFICstmrCdtTrf());
        assertEquals("MSG-20251126-001", doc.getFiToFICstmrCdtTrf().getGrpHdr().getMsgId());
        assertEquals(1, doc.getFiToFICstmrCdtTrf().getCdtTrfTxInf().size());
        assertEquals("John Doe", doc.getFiToFICstmrCdtTrf().getCdtTrfTxInf().get(0).getDbtr().getNm());
    }

    @Test
    @DisplayName("Parse invalid pacs.008 - throws exception")
    void parsePacs008_InvalidXml_ThrowsException() {
        String xml = "<Invalid>XML</Invalid>";

        assertThrows(RuntimeException.class, () -> parserService.parsePacs008(xml));
    }

    @Test
    @DisplayName("Parse valid pacs.002 - returns document")
    void parsePacs002_ValidXml_ReturnsDocument() throws IOException {
        String xml = Files.readString(Paths.get("src/test/resources/pacs002_valid.xml"));

        com.banking.core.dto.iso20022.pacs002.Pacs002Document doc = parserService.parsePacs002(xml);

        assertNotNull(doc);
        assertNotNull(doc.getFiToFIPmtStsRpt());
        assertEquals("MSG-20251126-002", doc.getFiToFIPmtStsRpt().getGrpHdr().getMsgId());
        assertEquals("ACCP", doc.getFiToFIPmtStsRpt().getOrgnlGrpInfAndSts().getGrpSts());
        assertEquals(1, doc.getFiToFIPmtStsRpt().getTxInfAndSts().size());
        assertEquals("ACCP", doc.getFiToFIPmtStsRpt().getTxInfAndSts().get(0).getTxSts());
    }

    @Test
    @DisplayName("Parse valid camt.054 - returns document")
    void parseCamt054_ValidXml_ReturnsDocument() throws IOException {
        String xml = Files.readString(Paths.get("src/test/resources/camt054_valid.xml"));

        com.banking.core.dto.iso20022.camt054.Camt054Document doc = parserService.parseCamt054(xml);

        assertNotNull(doc);
        assertNotNull(doc.getBkToCstmrDbtCdtNtfctn());
        assertEquals("MSG-20251126-003", doc.getBkToCstmrDbtCdtNtfctn().getGrpHdr().getMsgId());
        assertEquals(1, doc.getBkToCstmrDbtCdtNtfctn().getNtfctn().size());
        assertEquals("NTF-001", doc.getBkToCstmrDbtCdtNtfctn().getNtfctn().get(0).getId());
        assertEquals("CRDT", doc.getBkToCstmrDbtCdtNtfctn().getNtfctn().get(0).getNtry().get(0).getCdtDbtInd());
    }
}
