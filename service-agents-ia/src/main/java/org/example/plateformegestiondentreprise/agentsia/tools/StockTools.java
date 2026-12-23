package org.example.plateformegestiondentreprise.agentsia.tools;

import feign.FeignException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.plateformegestiondentreprise.agentsia.clients.StockClient;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockAlert;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockLocation;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockPosition;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class StockTools {

    public static final String AUTHORIZATION_CONTEXT = "authorization";
    private final StockClient stock;

    public StockTools(StockClient stock) {
        this.stock = stock;
    }

    @Tool(description = "Consulter la quantité réellement disponible (hors réservations) d'un produit par SKU.")
    public Map<String, Object> consulterStock(@ToolParam(description = "Référence SKU exacte du produit") String sku,
                                               ToolContext context) {
        String reference = normalize(sku);
        if (reference.isEmpty() || reference.length() > 64) {
            return Map.of("error", "Une référence SKU valide, de 64 caractères maximum, est nécessaire.");
        }
        try {
            if (!reference.matches("[A-Z0-9][A-Z0-9._-]{0,63}")) {
                var positions = stock.readDashboard(authorization(context)).positions().stream()
                        .filter(position -> normalize(position.sku()).equals(reference)).toList();
                if (positions.isEmpty()) return notFound(reference);
                return Map.of("sku", reference, "availableQuantity", positions.stream().mapToLong(StockPosition::availableQuantity).sum());
            }
            var response = stock.getStock(reference, authorization(context));
            return Map.of("sku", response.sku(), "availableQuantity", response.quantity());
        } catch (FeignException.NotFound exception) {
            return notFound(reference);
        } catch (FeignException exception) {
            return unavailable(exception);
        }
    }

    @Tool(description = "Lister les références en rupture, critiques ou sous leur seuil minimum. Les quantités sont agrégées par SKU sur les entrepôts.")
    public Map<String, Object> listerStocksCritiques(ToolContext context) {
        try {
            Map<String, List<StockPosition>> bySku = stock.readDashboard(authorization(context)).positions().stream()
                    .collect(Collectors.groupingBy(position -> normalize(position.sku()), LinkedHashMap::new, Collectors.toList()));
            List<StockAlert> alerts = bySku.entrySet().stream()
                    .map(entry -> alert(entry.getKey(), entry.getValue()))
                    .filter(alert -> !"NORMAL".equals(alert.status()))
                    .toList();
            return Map.of("alerts", alerts);
        } catch (FeignException exception) {
            return unavailable(exception);
        }
    }

    @Tool(description = "Localiser une référence SKU dans les entrepôts et obtenir les quantités disponibles et réservées par emplacement.")
    public Map<String, Object> localiserStock(@ToolParam(description = "Référence SKU exacte du produit") String sku,
                                            ToolContext context) {
        String reference = normalize(sku);
        if (reference.isEmpty() || reference.length() > 64) return Map.of("error", "Une référence SKU valide est nécessaire.");
        try {
            List<StockLocation> locations = stock.readDashboard(authorization(context)).positions().stream()
                    .filter(position -> normalize(position.sku()).equals(reference))
                    .map(position -> new StockLocation(position.warehouseName(), position.availableQuantity(),
                            position.reservedQuantity(), position.minQuantity()))
                    .toList();
            return Map.of("sku", reference, "locations", locations);
        } catch (FeignException exception) {
            return unavailable(exception);
        }
    }

    private StockAlert alert(String sku, List<StockPosition> positions) {
        long available = positions.stream().mapToLong(StockPosition::availableQuantity).sum();
        long minimum = positions.stream().mapToLong(StockPosition::minQuantity).sum();
        String status = available <= 0 ? "RUPTURE" : available < minimum / 2.0 ? "CRITIQUE" :
                available < minimum ? "SOUS_SEUIL" : "NORMAL";
        return new StockAlert(sku, available, minimum, status);
    }

    private String normalize(String sku) {
        return sku == null ? "" : sku.trim().toUpperCase(Locale.ROOT);
    }

    private Map<String, Object> notFound(String reference) {
        return Map.of("sku", reference, "found", false, "message", "Aucun stock enregistré pour cette référence.");
    }

    private String authorization(ToolContext context) {
        Object authorization = context.getContext().get(AUTHORIZATION_CONTEXT);
        if (!(authorization instanceof String value) || !value.startsWith("Bearer ")) {
            throw new IllegalStateException("Session authentifiée nécessaire pour consulter le stock.");
        }
        return value;
    }

    private Map<String, Object> unavailable(FeignException exception) {
        String message = exception.status() == 401 || exception.status() == 403
                ? "Accès au stock refusé pour cette session."
                : "Le service Stock est temporairement indisponible.";
        return Map.of("error", message);
    }
}
