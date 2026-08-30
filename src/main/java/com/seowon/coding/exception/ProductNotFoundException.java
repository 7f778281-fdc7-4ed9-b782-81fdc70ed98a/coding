package com.seowon.coding.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long productId) {
        super("Product not Found with id: " + productId);
    }
}
