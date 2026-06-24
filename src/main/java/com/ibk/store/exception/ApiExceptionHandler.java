package com.ibk.store.exception;

import java.net.URI;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail dataIntegrityViolationException(Exception ex) {
        return problem(HttpStatus.NOT_FOUND, "Producto ya referenciado", ex.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail notFound(NotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler({BusinessConflictException.class, InsufficientStockException.class, OptimisticLockingFailureException.class})
    ProblemDetail conflict(Exception ex) {
        return problem(HttpStatus.CONFLICT, "Conflicto de negocio", ex.getMessage());
    }

    @ExceptionHandler(ServerWebInputException.class)
    ProblemDetail invalidRequest(ServerWebInputException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Solicitud inválida", ex.getReason());
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail == null ? title : detail);
        body.setTitle(title);
        body.setType(URI.create("https://api.store.local/problems/" + status.value()));
        return body;
    }
}
