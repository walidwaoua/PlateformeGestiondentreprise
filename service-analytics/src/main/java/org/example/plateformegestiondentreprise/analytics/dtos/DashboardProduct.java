package org.example.plateformegestiondentreprise.analytics.dtos;

import java.util.List;

public record DashboardProduct(String sku, String name, String category, boolean active,
                               long quantity, long threshold, List<StockPosition> positions) {
}
