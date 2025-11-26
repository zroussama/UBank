package com.banking.core.service.parser;

import com.banking.core.dto.iso20022.camt054.Camt054Document;
import com.banking.core.dto.iso20022.pacs002.Pacs002Document;
import com.banking.core.dto.iso20022.pacs008.Pacs008Document;
import com.banking.core.service.impl.Iso20022ParserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IsoParserFactoryTest {

    @Mock
    private Iso20022ParserService parserService;

    private IsoParserFactory parserFactory;

    @BeforeEach
    void setUp() {
        List<IsoParser<?>> parsers = Arrays.asList(
                new Pacs008Parser(parserService),
                new Pacs002Parser(parserService),
                new Camt054Parser(parserService));
        parserFactory = new IsoParserFactory(parsers);
    }

    @Test
    @DisplayName("Get parser for pacs.008 - returns Pacs008Parser")
    void getParser_Pacs008_ReturnsCorrectParser() {
        IsoParser<Pacs008Document> parser = parserFactory.getParser("pacs.008");
        assertTrue(parser instanceof Pacs008Parser);
    }

    @Test
    @DisplayName("Get parser for pacs.002 - returns Pacs002Parser")
    void getParser_Pacs002_ReturnsCorrectParser() {
        IsoParser<Pacs002Document> parser = parserFactory.getParser("pacs.002");
        assertTrue(parser instanceof Pacs002Parser);
    }

    @Test
    @DisplayName("Get parser for camt.054 - returns Camt054Parser")
    void getParser_Camt054_ReturnsCorrectParser() {
        IsoParser<Camt054Document> parser = parserFactory.getParser("camt.054");
        assertTrue(parser instanceof Camt054Parser);
    }

    @Test
    @DisplayName("Get parser for unknown type - throws exception")
    void getParser_UnknownType_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> parserFactory.getParser("unknown.type"));
    }
}
