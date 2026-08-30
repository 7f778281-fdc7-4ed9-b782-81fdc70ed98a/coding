package com.seowon.coding.domain.model.strategy;

public interface TaxStrategy {
    Double calculateTax(double percentage, boolean includeTax, int price);
}
