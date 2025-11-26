package com.banking.core.service.parser;

import com.banking.core.dto.iso20022.pacs008.Pacs008Document;
import com.banking.core.service.impl.Iso20022ParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class Pacs008Parser implements IsoParser<Pacs008Document> {

    private final Iso20022ParserService parserService;

    @Override
    public Pacs008Document parse(String xml) {
        return parserService.parsePacs008(xml);
    }

    @Override
    public boolean supports(String messageType) {
        return "pacs.008".equals(messageType);
    }
}
