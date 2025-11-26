package com.banking.core.service.parser;

public interface IsoParser<T> {
    T parse(String xml);

    boolean supports(String messageType);
}
