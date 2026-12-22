package org.example.plateformegestiondentreprise.stock.dtos;

import java.util.List;

public record StockDashboardResponse(List<StockPositionResponse> positions,
                                     List<StockMovementDayResponse> movements) {
}
