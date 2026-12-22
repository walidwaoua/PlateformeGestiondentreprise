package org.example.plateformegestiondentreprise.analytics.services;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.plateformegestiondentreprise.analytics.clients.CatalogueClient;
import org.example.plateformegestiondentreprise.analytics.clients.CommandeClient;
import org.example.plateformegestiondentreprise.analytics.clients.StockClient;
import org.example.plateformegestiondentreprise.analytics.dtos.CatalogueProduct;
import org.example.plateformegestiondentreprise.analytics.dtos.DashboardProduct;
import org.example.plateformegestiondentreprise.analytics.dtos.DashboardResponse;
import org.example.plateformegestiondentreprise.analytics.dtos.StockPosition;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final CatalogueClient catalogue;
    private final StockClient stock;
    private final CommandeClient commandes;
    private final DashboardCache cache;

    public DashboardService(CatalogueClient catalogue, StockClient stock, CommandeClient commandes, DashboardCache cache) {
        this.catalogue = catalogue;
        this.stock = stock;
        this.commandes = commandes;
        this.cache = cache;
    }

    public DashboardResponse readDashboard() {
        return cache.readDashboard().orElseGet(this::refreshDashboard);
    }

    public DashboardResponse refreshDashboard() {
        long startedAt = System.currentTimeMillis();
        var catalogueProducts = catalogue.findProducts();
        var stockSnapshot = stock.readDashboard();
        var orders = commandes.findOrders();

        Map<String, List<StockPosition>> stocksBySku = stockSnapshot.positions().stream()
                .collect(Collectors.groupingBy(position -> normalize(position.sku()), LinkedHashMap::new, Collectors.toList()));

        List<DashboardProduct> products = new ArrayList<>();
        for (CatalogueProduct product : catalogueProducts) {
            var positions = stocksBySku.remove(normalize(product.sku()));
            boolean active = "ACTIVE".equals(product.status());
            if (active || positions != null) {
                products.add(product(product.sku(), product.name(), product.category(), active,
                        positions == null ? List.of() : positions));
            }
        }

        stocksBySku.forEach((sku, positions) ->
                products.add(product(sku, sku, "Hors catalogue", false, positions)));
        var dashboard = new DashboardResponse(products, stockSnapshot.movements(), orders, Instant.now());
        cache.storeDashboard(dashboard, startedAt);
        return dashboard;
    }

    private DashboardProduct product(String sku, String name, String category, boolean active,
                                     List<StockPosition> positions) {
        long quantity = positions.stream().mapToLong(position -> (long) position.quantity() - position.reservedQuantity()).sum();
        long threshold = positions.stream().mapToLong(StockPosition::minQuantity).sum();
        return new DashboardProduct(sku, name, category, active, quantity, threshold, positions);
    }

    private String normalize(String sku) {
        return sku.toUpperCase(Locale.ROOT);
    }
}
