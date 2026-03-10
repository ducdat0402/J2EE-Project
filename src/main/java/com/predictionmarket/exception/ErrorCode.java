package com.predictionmarket.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    USER_ALREADY_EXISTS(HttpStatus.CONFLICT, "User with this email or username already exists"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid email or password"),

    MARKET_NOT_FOUND(HttpStatus.NOT_FOUND, "Market not found"),
    MARKET_CLOSED(HttpStatus.BAD_REQUEST, "Market is closed or expired"),
    MARKET_ALREADY_RESOLVED(HttpStatus.BAD_REQUEST, "Market is already resolved"),
    OUTCOME_NOT_FOUND(HttpStatus.NOT_FOUND, "Outcome not found"),
    OUTCOME_NOT_IN_MARKET(HttpStatus.BAD_REQUEST, "Outcome does not belong to this market"),

    INSUFFICIENT_BALANCE(HttpStatus.BAD_REQUEST, "Insufficient balance"),

    STATUS_NOT_FOUND(HttpStatus.NOT_FOUND, "Status not found"),

    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "Category not found"),

    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Unauthorized"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Access denied");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
