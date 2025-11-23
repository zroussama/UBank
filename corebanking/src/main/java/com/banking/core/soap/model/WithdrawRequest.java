package com.banking.core.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "iban",
        "amount"
})
@XmlRootElement(name = "withdrawRequest", namespace = "http://banking.com/core/soap")
@Data
public class WithdrawRequest {
    @XmlElement(required = true)
    protected String iban;
    @XmlElement(required = true)
    protected BigDecimal amount;
}
