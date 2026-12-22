package org.example.plateformegestiondentreprise.analytics.clients;

import java.util.List;
import org.example.plateformegestiondentreprise.analytics.dtos.OrderSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "service-commande")
public interface CommandeClient {

    @GetMapping("/api/commandes")
    List<OrderSummary> findOrders();
}
