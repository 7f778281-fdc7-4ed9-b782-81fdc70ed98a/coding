package com.seowon.coding.domain.model;

import jakarta.validation.constraints.Email;
import java.util.List;

public record OrderRequest(
    String customerName,
    @Email
    String customerEmail,
    List<ProductDto> products
) {

}
