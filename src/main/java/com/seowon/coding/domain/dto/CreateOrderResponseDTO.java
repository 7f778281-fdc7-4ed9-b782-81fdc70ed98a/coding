package com.seowon.coding.domain.dto;


import com.seowon.coding.domain.model.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderResponseDTO {

    private String customerName;

    private String customerEmail;

    private List<Product> products;

}