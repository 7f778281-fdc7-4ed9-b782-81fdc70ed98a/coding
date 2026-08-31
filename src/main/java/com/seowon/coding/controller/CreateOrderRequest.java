package com.seowon.coding.controller;

import com.seowon.coding.controller.dto.Products;
import com.seowon.coding.domain.model.Product;
import java.util.List;

public record CreateOrderRequest(
        String customerName,
        String customerEmail,
        Products products) {

}
