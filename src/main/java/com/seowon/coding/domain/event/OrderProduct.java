package com.seowon.coding.domain.event;

import lombok.Data;

@Data
public class OrderProduct {
    private Long productId;
    private int quantity;
}
