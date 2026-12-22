package org.example.plateformegestiondentreprise.commande.exceptions;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CommandeExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(CommandeExceptionHandler.class);


    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail referenceInconnue() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Référence inconnue dans le stock");
    }

    @ExceptionHandler({FeignException.Unauthorized.class, FeignException.Forbidden.class})
    public ProblemDetail stockAccessDenied(FeignException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(exception.status()), "Accès au stock refusé");
    }

    @ExceptionHandler(FeignException.class)
    public ProblemDetail stockIndisponible(FeignException exception) {
        LOGGER.warn("Stock request failed: status={}, type={}", exception.status(), exception.getClass().getSimpleName());
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Le service de stock est indisponible");
    }
}
