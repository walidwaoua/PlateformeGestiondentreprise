package org.example.plateformegestiondentreprise.commande.dtos;

public record VerificationCommandeResponse(
        String sku, int quantiteDemandee, int quantiteEnStock, boolean disponible) {
}
