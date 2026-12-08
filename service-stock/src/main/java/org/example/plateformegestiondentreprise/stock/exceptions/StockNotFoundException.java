package org.example.plateformegestiondentreprise.stock.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class StockNotFoundException extends ResponseStatusException {

    public StockNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Référence inconnue dans le stock");
    }
}
