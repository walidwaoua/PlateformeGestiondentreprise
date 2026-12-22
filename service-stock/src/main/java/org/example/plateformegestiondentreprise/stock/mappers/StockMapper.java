package org.example.plateformegestiondentreprise.stock.mappers;

import org.example.plateformegestiondentreprise.stock.dtos.StockResponse;
import org.springframework.stereotype.Component;

@Component
public class StockMapper {

    public StockResponse toResponse(String sku, long quantity) {
        return new StockResponse(sku, Math.toIntExact(quantity));
    }
}
