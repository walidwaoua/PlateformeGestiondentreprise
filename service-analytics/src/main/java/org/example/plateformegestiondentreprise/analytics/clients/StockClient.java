package org.example.plateformegestiondentreprise.analytics.clients;

import org.example.plateformegestiondentreprise.analytics.dtos.StockSnapshot;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "service-stock")
public interface StockClient {

    @GetMapping("/api/stock/dashboard")
    StockSnapshot readDashboard();
}
