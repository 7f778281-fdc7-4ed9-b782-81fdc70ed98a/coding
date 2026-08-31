package com.seowon.coding.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.List;

@Getter
public class OrderRequestDTO {
    @NotEmpty
    private String customerName;
    @NotEmpty
    private String customerEmail;
    @NotNull
    private List<ProductListDTO> products;

}

