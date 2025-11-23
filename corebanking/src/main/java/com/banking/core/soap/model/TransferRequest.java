package com.banking.core.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "fromIban",
        "toIban",
        "amount"
})
@XmlRootElement(name = "transferRequest", namespace = "http://banking.com/core/soap")
@Data
public class TransferRequest {
    @XmlElement(required = true)
    protected String fromIban;
    @XmlElement(required = true)
    protected String toIban;
    @XmlElement(required = true)
    protected BigDecimal amount;
}
