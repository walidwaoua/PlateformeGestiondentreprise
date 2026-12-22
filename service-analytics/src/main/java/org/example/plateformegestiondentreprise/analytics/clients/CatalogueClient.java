package org.example.plateformegestiondentreprise.analytics.clients;

import java.util.List;
import org.example.plateformegestiondentreprise.analytics.dtos.CatalogueProduct;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "service-catalogue")
public interface CatalogueClient {

    @GetMapping("/api/catalogue/products")
    List<CatalogueProduct> findProducts();
}
