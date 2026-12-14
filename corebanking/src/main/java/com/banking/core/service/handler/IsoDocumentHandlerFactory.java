package com.banking.core.service.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Dispatches parsed ISO 20022 documents to the matching {@link IsoDocumentHandler}.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class IsoDocumentHandlerFactory {

    private final List<IsoDocumentHandler<?>> handlers;

    public void dispatch(String messageType, Object document) {
        if (document == null) {
            log.warn("Cannot dispatch null ISO 20022 document for messageType={}", messageType);
            return;
        }

        handlers.stream()
                .filter(handler -> handler.supports(messageType) && handler.getDocumentType().isInstance(document))
                .findFirst()
                .ifPresentOrElse(
                        handler -> invokeHandler(handler, document),
                        () -> log.warn("No handler registered for messageType={} and document={}",
                                messageType, document.getClass().getName()));
    }

    private <T> void invokeHandler(IsoDocumentHandler<T> handler, Object document) {
        handler.handle(handler.getDocumentType().cast(document));
    }
}
