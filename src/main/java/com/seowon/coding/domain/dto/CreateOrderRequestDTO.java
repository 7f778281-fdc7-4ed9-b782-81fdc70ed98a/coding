package com.seowon.coding.domain.dto;

import com.seowon.coding.service.OrderProduct;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequestDTO {

    private final String customerName;
    private final String customerEmail;
    private final List<OrderProduct> products;
}
