package org.example.plateformegestiondentreprise.catalogue.restcontrollers;

import java.util.List;
import org.example.plateformegestiondentreprise.catalogue.dtos.CatalogueProductResponse;
import org.example.plateformegestiondentreprise.catalogue.services.CatalogueService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    private final CatalogueService catalogue;

    public CatalogueController(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping("/products")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<CatalogueProductResponse> findProducts() {
        return catalogue.findProducts();
    }

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "catalogue-public-ok";
    }
}
