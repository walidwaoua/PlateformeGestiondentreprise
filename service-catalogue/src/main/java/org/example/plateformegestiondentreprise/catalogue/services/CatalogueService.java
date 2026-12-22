package org.example.plateformegestiondentreprise.catalogue.services;

import java.util.List;
import org.example.plateformegestiondentreprise.catalogue.dtos.CatalogueProductResponse;
import org.example.plateformegestiondentreprise.catalogue.repositories.CatalogueQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogueService {

    private final CatalogueQueryRepository repository;

    public CatalogueService(CatalogueQueryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CatalogueProductResponse> findProducts() {
        return repository.findProducts();
    }
}
