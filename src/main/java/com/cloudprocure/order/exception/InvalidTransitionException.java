package com.cloudprocure.order.exception;

public class InvalidTransitionException extends BusinessRuleException {
    public InvalidTransitionException(String message) {
        super(message);
    }
}
