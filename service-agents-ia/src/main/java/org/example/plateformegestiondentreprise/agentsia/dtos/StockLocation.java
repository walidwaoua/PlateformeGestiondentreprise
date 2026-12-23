package org.example.plateformegestiondentreprise.agentsia.dtos;

public record StockLocation(String warehouse, long availableQuantity, int reservedQuantity, int minQuantity) {}
