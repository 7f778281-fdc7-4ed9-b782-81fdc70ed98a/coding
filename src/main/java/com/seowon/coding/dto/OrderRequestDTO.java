package com.seowon.coding.dto;

import com.seowon.coding.service.OrderProduct;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrderRequestDTO(@NotEmpty String customerName, @NotEmpty String customerEmail, @NotEmpty List<OrderProduct> products) {
}
