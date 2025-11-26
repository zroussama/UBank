package com.banking.core.service.parser;

import com.banking.core.dto.iso20022.pacs002.Pacs002Document;
import com.banking.core.service.impl.Iso20022ParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class Pacs002Parser implements IsoParser<Pacs002Document> {

    private final Iso20022ParserService parserService;

    @Override
    public Pacs002Document parse(String xml) {
        return parserService.parsePacs002(xml);
    }

    @Override
    public boolean supports(String messageType) {
        return "pacs.002".equals(messageType);
    }
}
