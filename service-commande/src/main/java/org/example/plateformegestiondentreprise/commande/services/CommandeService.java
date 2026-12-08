package org.example.plateformegestiondentreprise.commande.services;

import org.example.plateformegestiondentreprise.commande.clients.StockClient;
import org.example.plateformegestiondentreprise.commande.dtos.StockDisponibilite;
import org.example.plateformegestiondentreprise.commande.dtos.VerificationCommandeRequest;
import org.example.plateformegestiondentreprise.commande.dtos.VerificationCommandeResponse;
import org.springframework.stereotype.Service;

@Service
public class CommandeService {

    private final StockClient stockClient;

    public CommandeService(StockClient stockClient) {
        this.stockClient = stockClient;
    }

    public VerificationCommandeResponse verifier(VerificationCommandeRequest demande) {
        StockDisponibilite stock = stockClient.getStock(demande.sku());
        return new VerificationCommandeResponse(
                stock.sku(), demande.quantite(), stock.quantity(), stock.quantity() >= demande.quantite());
    }
}
