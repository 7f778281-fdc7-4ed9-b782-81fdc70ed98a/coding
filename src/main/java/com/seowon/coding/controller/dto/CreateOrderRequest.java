package com.seowon.coding.controller.dto;

import com.seowon.coding.service.OrderProduct;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateOrderRequest(@NotBlank String customerName, @NotBlank @Email String customerEmail, List<OrderProductRequest> product) {
    //String customerName
}
