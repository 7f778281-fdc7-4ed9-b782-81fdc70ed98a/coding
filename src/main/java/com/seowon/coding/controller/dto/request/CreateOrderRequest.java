package com.seowon.coding.controller.dto.request;

import com.seowon.coding.service.OrderProduct;

import java.util.List;

public record CreateOrderRequest(
    String customerName,
    String customerEmail,
    List<OrderProduct> products
) {
}

