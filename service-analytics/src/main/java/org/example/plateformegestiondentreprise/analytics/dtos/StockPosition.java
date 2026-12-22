package org.example.plateformegestiondentreprise.analytics.dtos;

public record StockPosition(long id, Long productId, String sku, long warehouseId, String warehouseName,
                            int quantity, int reservedQuantity, int minQuantity) {
}
