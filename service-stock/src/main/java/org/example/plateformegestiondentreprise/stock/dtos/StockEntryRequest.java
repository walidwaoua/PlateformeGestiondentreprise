package org.example.plateformegestiondentreprise.stock.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockEntryRequest(@NotNull @Positive Long stockId, @NotNull @Positive Integer quantity) {
}
