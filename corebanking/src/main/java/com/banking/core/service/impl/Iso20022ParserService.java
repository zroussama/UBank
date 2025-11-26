package com.banking.core.service.impl;

import com.banking.core.dto.iso20022.pacs008.Pacs008Document;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.StringReader;
import java.net.URL;

@Service
@Slf4j
public class Iso20022ParserService {

    private final XmlMapper xmlMapper;

    public Iso20022ParserService() {
        this.xmlMapper = new XmlMapper();
        this.xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public Pacs008Document parsePacs008(String xml) {
        try {
            // 1. Validate against XSD
            validateXml(xml, "pacs.008.001.08.xsd");

            // 2. Parse XML to DTO
            return xmlMapper.readValue(xml, Pacs008Document.class);
        } catch (IOException e) {
            log.error("Error parsing pacs.008 XML", e);
            throw new RuntimeException("Error parsing pacs.008 XML", e);
        }
    }

    public com.banking.core.dto.iso20022.pacs002.Pacs002Document parsePacs002(String xml) {
        try {
            // 1. Validate against XSD
            validateXml(xml, "pacs.002.001.10.xsd");

            // 2. Parse XML to DTO
            return xmlMapper.readValue(xml, com.banking.core.dto.iso20022.pacs002.Pacs002Document.class);
        } catch (IOException e) {
            log.error("Error parsing pacs.002 XML", e);
            throw new RuntimeException("Error parsing pacs.002 XML", e);
        }
    }

    public com.banking.core.dto.iso20022.camt054.Camt054Document parseCamt054(String xml) {
        try {
            // 1. Validate against XSD
            validateXml(xml, "camt.054.001.08.xsd");

            // 2. Parse XML to DTO
            return xmlMapper.readValue(xml, com.banking.core.dto.iso20022.camt054.Camt054Document.class);
        } catch (IOException e) {
            log.error("Error parsing camt.054 XML", e);
            throw new RuntimeException("Error parsing camt.054 XML", e);
        }
    }

    private void validateXml(String xml, String schemaName) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            URL schemaUrl = getClass().getResource("/xsd/" + schemaName);
            if (schemaUrl == null) {
                throw new RuntimeException("Schema not found: " + schemaName);
            }
            Schema schema = factory.newSchema(schemaUrl);
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(new StringReader(xml)));
        } catch (Exception e) {
            log.error("XML Validation failed for schema: {}", schemaName, e);
            throw new RuntimeException("XML Validation failed: " + e.getMessage(), e);
        }
    }
}
