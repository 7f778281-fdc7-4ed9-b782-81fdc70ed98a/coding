package com.seowon.coding.dto.request;

public class ProductRequest {
    private long productId;
    private int quantity;

    public ProductRequest(long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }
}
