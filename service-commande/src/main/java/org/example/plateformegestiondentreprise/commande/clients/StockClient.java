package org.example.plateformegestiondentreprise.commande.clients;

import org.example.plateformegestiondentreprise.commande.dtos.StockDisponibilite;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-stock")
public interface StockClient {

    @GetMapping("/api/stock/{sku}")
    StockDisponibilite getStock(@PathVariable("sku") String sku);
}
