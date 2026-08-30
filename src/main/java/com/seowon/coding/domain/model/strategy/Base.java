package com.seowon.coding.domain.model.strategy;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class Base implements BaseStrategy {
    @Override
    public Double calculateBase(Integer price) {
        return price == null ? 0.0 : price.doubleValue();
    }
}
