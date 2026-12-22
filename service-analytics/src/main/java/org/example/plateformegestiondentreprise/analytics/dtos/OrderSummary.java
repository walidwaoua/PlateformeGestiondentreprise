package org.example.plateformegestiondentreprise.analytics.dtos;

public record OrderSummary(long id, String orderNumber, String customer, String product, long quantity, String status) {
}
