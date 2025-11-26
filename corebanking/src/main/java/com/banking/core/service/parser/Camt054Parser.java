package com.banking.core.service.parser;

import com.banking.core.dto.iso20022.camt054.Camt054Document;
import com.banking.core.service.impl.Iso20022ParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class Camt054Parser implements IsoParser<Camt054Document> {

    private final Iso20022ParserService parserService;

    @Override
    public Camt054Document parse(String xml) {
        return parserService.parseCamt054(xml);
    }

    @Override
    public boolean supports(String messageType) {
        return "camt.054".equals(messageType);
    }
}
