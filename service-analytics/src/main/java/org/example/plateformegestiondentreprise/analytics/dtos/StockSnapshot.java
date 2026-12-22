package org.example.plateformegestiondentreprise.analytics.dtos;

import java.util.List;

public record StockSnapshot(List<StockPosition> positions, List<MovementDay> movements) {
}
