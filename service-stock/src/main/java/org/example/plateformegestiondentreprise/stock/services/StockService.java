package org.example.plateformegestiondentreprise.stock.services;

import java.util.Locale;

import org.example.plateformegestiondentreprise.stock.dtos.StockResponse;
import org.example.plateformegestiondentreprise.stock.exceptions.StockNotFoundException;
import org.example.plateformegestiondentreprise.stock.mappers.StockMapper;
import org.example.plateformegestiondentreprise.stock.repositories.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final StockRepository repository;
    private final StockMapper mapper;

    public StockService(StockRepository repository, StockMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public StockResponse findBySku(String sku) {
        return repository.findById(sku.toUpperCase(Locale.ROOT))
                .map(mapper::toResponse)
                .orElseThrow(StockNotFoundException::new);
    }
}
