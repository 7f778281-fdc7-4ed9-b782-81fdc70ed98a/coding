package com.seowon.coding.domain.dto;

import com.seowon.coding.service.OrderProduct;

import java.util.List;

public record CreateOrderDto(String customerName, String customerEmail, List<OrderProduct> products){

}



//* Request body 예시:
//        * {
//        *   "customerName": "John Doe",
//        *   "customerEmail": "john@example.com",
//        *   "products": [
//        *     {"productId": 1, "quantity": 2},
//        *     {"productId": 3, "quantity": 1}
//        *   ]
//        * }