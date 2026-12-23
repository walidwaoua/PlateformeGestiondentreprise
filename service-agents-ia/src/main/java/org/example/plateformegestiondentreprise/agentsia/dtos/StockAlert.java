package org.example.plateformegestiondentreprise.agentsia.dtos;

public record StockAlert(String sku, long availableQuantity, long minQuantity, String status) {}
