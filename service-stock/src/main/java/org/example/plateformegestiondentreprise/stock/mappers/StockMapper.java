package org.example.plateformegestiondentreprise.stock.mappers;

import org.example.plateformegestiondentreprise.stock.dtos.StockResponse;
import org.example.plateformegestiondentreprise.stock.entities.StockItem;
import org.springframework.stereotype.Component;

@Component
public class StockMapper {

    public StockResponse toResponse(StockItem item) {
        return new StockResponse(item.getSku(), item.getQuantity());
    }
}
