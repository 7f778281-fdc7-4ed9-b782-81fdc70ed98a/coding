package com.seowon.coding.domain.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class OrderServiceDTO {

    @NotNull(message = "오류 : 상품의 ID는 필수입니다")
    private Long productId;

    @Min(value = 1, message = "오류 : 수량은 1개 이상이어야 합니다.")
    private int quantity;
}
