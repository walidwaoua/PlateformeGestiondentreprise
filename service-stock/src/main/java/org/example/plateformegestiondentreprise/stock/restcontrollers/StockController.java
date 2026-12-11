package org.example.plateformegestiondentreprise.stock.restcontrollers;

import org.example.plateformegestiondentreprise.stock.dtos.StockResponse;
import org.example.plateformegestiondentreprise.stock.services.StockService;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "stock-public-ok";
    }

    @GetMapping("/admin/ping")
    @PreAuthorize("hasRole('ADMIN')")
    public String pingAdmin() {
        return "stock-admin-ok";
    }

    @GetMapping("/{sku}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public StockResponse getStock(@PathVariable String sku) {
        return stockService.findBySku(sku);
    }
}
