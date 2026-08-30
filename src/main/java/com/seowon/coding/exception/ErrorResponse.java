package com.seowon.coding.exception;

import org.springframework.http.HttpStatus;

public record ErrorResponse(
    HttpStatus status,
    String message
) {

}
