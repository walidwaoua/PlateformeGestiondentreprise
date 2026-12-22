package org.example.plateformegestiondentreprise.commande.dtos;

public record OrderSummaryResponse(long id, String orderNumber, String customer, String product,
                                   long quantity, String status) {
}
