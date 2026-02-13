package com.fulfilment.application.monolith.associations.domain.exceptions;

public class InvalidFulfillmentRequestException extends RuntimeException {
    private final String field;
    
    public InvalidFulfillmentRequestException(String message) {
        super(message);
        this.field = null;
    }
    
    public InvalidFulfillmentRequestException(String message, String field) {
        super(message);
        this.field = field;
    }
    
    public String getField() {
        return field;
    }
}
