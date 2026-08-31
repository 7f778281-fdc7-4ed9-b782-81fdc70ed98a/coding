package com.seowon.coding.service;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public interface ExtendPolicy {
    // 세율 정책
    double taxPolicy(double price);

    // 반올림 정책
    BigDecimal scaleHalfUpPolicy(double price);
}
