package com.seowon.coding.controller.dto;

import java.util.List;

public record Products( List<Long> productIds,
                        List<Integer> quantities) {

}
