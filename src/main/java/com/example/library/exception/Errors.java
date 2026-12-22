package com.example.library.exception;

import java.util.*;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.ProblemDetail;
import org.springframework.dao.DataIntegrityViolationException;
@RestControllerAdvice
public class Errors {
    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail missing() { return ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(400) /* TODO missing resource */, "Record not found"); }

    @ExceptionHandler(SecurityException.class)
    public ProblemDetail denied() { return ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(403), "Different borrower"); }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail conflict(IllegalStateException e) { return ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(409), e.getMessage()); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail duplicate() { return ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(409), "Database constraint violated"); }
}
