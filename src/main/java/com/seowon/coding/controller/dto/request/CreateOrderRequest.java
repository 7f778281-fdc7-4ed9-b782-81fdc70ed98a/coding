package com.seowon.coding.controller.dto.request;

import java.util.List;

public record CreateOrderRequest(
    String customerName,
    String customerEmail,
    List<ProductItem> products
) {
}

