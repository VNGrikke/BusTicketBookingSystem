package com.ra.base_spring_boot.dto.response.ticket.pay;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class InvoiceDTO {
    private String  invoiceCode;     // VD: INV-<paymentCode>
    private Double  subtotal;
    private Double  tax;             // nếu không có VAT -> 0
    private Double  total;
    private List<InvoiceLineDTO> lines;
}
