package org.example.plateformegestiondentreprise.commande.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record VerificationCommandeRequest(
        @NotNull @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9_-]{0,63}") String sku,
        @NotNull @Positive Integer quantite) {
}
