package com.seowon.coding.dto.request;

import java.util.List;

public class OrderCreateRequest {

    private String customerName;
    private String customerEmail;
    private List<ProductRequest> products;

    public OrderCreateRequest(String customerName, String customerEmail, List<ProductRequest> products) {
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.products = products;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public List<ProductRequest> getProducts() {
        return products;
    }

    public List<Long> getProductIds() {
        return products.stream().map(ProductRequest::getProductId).toList();
    }

    public List<Integer> getQuantities() {
        return products.stream().map(ProductRequest::getQuantity).toList();
    }
}
