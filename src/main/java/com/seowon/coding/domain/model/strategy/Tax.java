package com.seowon.coding.domain.model.strategy;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class Tax implements TaxStrategy{
    private final BaseStrategy baseStrategy;

    @Override
    public Double calculateTax(double percentage, boolean includeTax, int price) {
        double base = baseStrategy.calculateBase(price);
        double changed = base + (base * (percentage / 100.0));
        if (includeTax) {
            changed = changed * 1.1;
        }
        return changed;
    }
}
