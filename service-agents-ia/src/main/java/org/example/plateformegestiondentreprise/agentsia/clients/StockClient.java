package org.example.plateformegestiondentreprise.agentsia.clients;

import org.example.plateformegestiondentreprise.agentsia.dtos.StockResponse;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockSnapshot;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "service-stock", path = "/api/stock")
public interface StockClient {

    @GetMapping("/{sku}")
    StockResponse getStock(@PathVariable("sku") String sku, @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);

    @GetMapping("/dashboard")
    StockSnapshot readDashboard(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);
}
