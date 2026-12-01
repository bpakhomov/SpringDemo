package com.example.application_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class WorkflowStartException extends RuntimeException {
    public WorkflowStartException(String message, Throwable cause) {
        super(message, cause);
    }
}
