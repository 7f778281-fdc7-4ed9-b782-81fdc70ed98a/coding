package com.seowon.coding.domain.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequestDTO {

    private String customerName;

    private String customerEmail;

    private List<Long> productIds;

    private List<Integer> quantities;
}