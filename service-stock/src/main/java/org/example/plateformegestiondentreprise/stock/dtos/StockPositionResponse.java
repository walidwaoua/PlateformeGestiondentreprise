package org.example.plateformegestiondentreprise.stock.dtos;

public record StockPositionResponse(long id, Long productId, String sku, long warehouseId,
                                    String warehouseName, int quantity, int reservedQuantity, int minQuantity) {
}
