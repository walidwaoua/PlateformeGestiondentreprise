package org.example.plateformegestiondentreprise.commande.exceptions;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CommandeExceptionHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail referenceInconnue() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Référence inconnue dans le stock");
    }

    @ExceptionHandler(FeignException.class)
    public ProblemDetail stockIndisponible() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Le service de stock est indisponible");
    }
}
