package com.seowon.coding.domain.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * 필요한 정보를 포함하도록 구성합니다.
 */
@Getter
@Setter
@RequiredArgsConstructor
public class OrderCreatedEvent {
    private String customerName;
    private String customerEmail;
    private List<OrderProduct> products;
}
