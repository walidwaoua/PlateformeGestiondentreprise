package org.example.plateformegestiondentreprise.stock.restcontrollers;

import java.security.Principal;
import jakarta.validation.Valid;
import org.example.plateformegestiondentreprise.stock.dtos.StockDashboardResponse;
import org.example.plateformegestiondentreprise.stock.dtos.StockEntryRequest;
import org.example.plateformegestiondentreprise.stock.dtos.StockResponse;
import org.example.plateformegestiondentreprise.stock.services.StockDashboardService;
import org.example.plateformegestiondentreprise.stock.services.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;
    private final StockDashboardService dashboardService;

    public StockController(StockService stockService, StockDashboardService dashboardService) {
        this.stockService = stockService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public StockDashboardResponse dashboard() {
        return dashboardService.readDashboard();
    }

    @PostMapping("/entries")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public void registerEntry(@Valid @RequestBody StockEntryRequest request, Principal principal) {
        dashboardService.registerEntry(request, principal.getName());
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
