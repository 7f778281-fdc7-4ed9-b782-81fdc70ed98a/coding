package com.seowon.coding.controller.dto;

import java.util.ArrayList;
import java.util.List;

public record CreateOrderRequestDto(
        String customerName,
        String customerEmail,
        List<Product> products
) {
    public record Product(
            Long productId,
            int quantity
    ) {};

    public List<Long> getProductsIds() {
        ArrayList<Long> productsIds = new ArrayList<>();
        for (Product p : products) {
            productsIds.add(p.productId);
        }

        return productsIds;
    }

    public List<Integer> getQuantities() {
        ArrayList<Integer> quantities = new ArrayList<>();
        for (Product p : products) {
            quantities.add(p.quantity);
        }

        return quantities;
    }
}
