package io.peerislands.assignment.orderprocessing.web.error;

import org.springframework.http.HttpStatus;

public class NotFoundException extends ApiError {
    public NotFoundException(String message) { super(message, HttpStatus.NOT_FOUND); }
}
