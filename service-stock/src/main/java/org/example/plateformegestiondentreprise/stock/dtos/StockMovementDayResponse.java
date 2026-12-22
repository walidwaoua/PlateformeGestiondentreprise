package org.example.plateformegestiondentreprise.stock.dtos;

import java.time.LocalDate;

public record StockMovementDayResponse(LocalDate date, long incoming, long outgoing) {
}
