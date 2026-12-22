package org.example.plateformegestiondentreprise.catalogue.services;

import java.util.List;
import org.example.plateformegestiondentreprise.catalogue.dtos.CatalogueProductResponse;
import org.example.plateformegestiondentreprise.catalogue.repositories.CatalogueQueryRepository;
import org.springframework.stereotype.Service;

@Service
public class CatalogueService {

    private final CatalogueQueryRepository repository;
    private final CatalogueCache cache;

    public CatalogueService(CatalogueQueryRepository repository, CatalogueCache cache) {
        this.repository = repository;
        this.cache = cache;
    }

    public List<CatalogueProductResponse> findProducts() {
        return cache.readProducts().orElseGet(() -> {
            List<CatalogueProductResponse> products = repository.findProducts();
            cache.storeProducts(products);
            return products;
        });
    }
}
