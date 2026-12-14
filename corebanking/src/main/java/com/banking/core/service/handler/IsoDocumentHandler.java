package com.banking.core.service.handler;

/**
 * Strategy interface for handling a specific parsed ISO 20022 document type.
 *
 * @param <T> the parsed ISO 20022 document type
 */
public interface IsoDocumentHandler<T> {

    boolean supports(String messageType);

    Class<T> getDocumentType();

    void handle(T document);
}
