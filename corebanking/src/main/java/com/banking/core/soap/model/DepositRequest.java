package com.banking.core.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "iban",
        "amount"
})
@XmlRootElement(name = "depositRequest", namespace = "http://banking.com/core/soap")
@Data
public class DepositRequest {
    @XmlElement(required = true)
    protected String iban;
    @XmlElement(required = true)
    protected BigDecimal amount;
}
