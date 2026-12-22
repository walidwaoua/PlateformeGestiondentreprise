package org.example.plateformegestiondentreprise.analytics.exceptions;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class DashboardExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(DashboardExceptionHandler.class);

    @ExceptionHandler(FeignException.class)
    public ProblemDetail sourceUnavailable(FeignException exception) {
        LOGGER.warn("Dashboard source unavailable: status={}, type={}", exception.status(), exception.getClass().getSimpleName());
        if (exception.status() == 401 || exception.status() == 403) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(exception.status()), "Accès aux données refusé");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Un service métier nécessaire au tableau de bord est indisponible");
    }
}
