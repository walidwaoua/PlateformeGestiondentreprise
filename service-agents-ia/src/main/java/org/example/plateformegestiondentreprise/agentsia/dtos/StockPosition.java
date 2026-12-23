package org.example.plateformegestiondentreprise.agentsia.dtos;

public record StockPosition(long id, Long productId, String sku, long warehouseId, String warehouseName,
                            int quantity, int reservedQuantity, int minQuantity) {

    public long availableQuantity() {
        return (long) quantity - reservedQuantity;
    }
}
