package com.seowon.coding.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ExtendPolicyImpl implements ExtendPolicy{

    @Override
    public double taxPolicy(double price) {
        return price * 1.1;
    }

    @Override
    public BigDecimal scaleHalfUpPolicy(double price) {
        return BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP);
    }
}
