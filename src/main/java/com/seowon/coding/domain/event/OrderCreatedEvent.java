package com.seowon.coding.domain.event;

import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 필요한 정보를 포함하도록 구성합니다.
 */
public record OrderCreatedEvent(
    Long orderId,
    List<Long> productIds,
    List<Integer> quantities
) {

}
