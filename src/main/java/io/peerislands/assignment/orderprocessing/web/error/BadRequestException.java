package io.peerislands.assignment.orderprocessing.web.error;

import org.springframework.http.HttpStatus;

public class BadRequestException extends ApiError {
    public BadRequestException(String message) { super(message, HttpStatus.BAD_REQUEST); }
}
