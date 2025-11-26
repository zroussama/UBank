package com.banking.core.service.parser;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class IsoParserFactory {

    private final List<IsoParser<?>> parsers;

    @SuppressWarnings("unchecked")
    public <T> IsoParser<T> getParser(String messageType) {
        return (IsoParser<T>) parsers.stream()
                .filter(parser -> parser.supports(messageType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No parser found for message type: " + messageType));
    }
}
