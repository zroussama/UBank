package com.banking.core.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "newBalance"
})
@XmlRootElement(name = "withdrawResponse", namespace = "http://banking.com/core/soap")
@Data
public class WithdrawResponse {
    @XmlElement(required = true)
    protected BigDecimal newBalance;
}
