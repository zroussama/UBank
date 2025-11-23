package com.banking.core.soap.model;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "status"
})
@XmlRootElement(name = "transferResponse", namespace = "http://banking.com/core/soap")
@Data
public class TransferResponse {
    @XmlElement(required = true)
    protected String status;
}
