package org.example.plateformegestiondentreprise.stock.restcontrollers;

import org.example.plateformegestiondentreprise.stock.dtos.StockResponse;
import org.example.plateformegestiondentreprise.stock.services.StockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/{sku}")
    public StockResponse getStock(@PathVariable String sku) {
        return stockService.findBySku(sku);
    }
}
