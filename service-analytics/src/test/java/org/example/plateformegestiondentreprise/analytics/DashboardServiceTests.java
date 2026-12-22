package org.example.plateformegestiondentreprise.analytics;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.example.plateformegestiondentreprise.analytics.clients.CatalogueClient;
import org.example.plateformegestiondentreprise.analytics.clients.CommandeClient;
import org.example.plateformegestiondentreprise.analytics.clients.StockClient;
import org.example.plateformegestiondentreprise.analytics.dtos.CatalogueProduct;
import org.example.plateformegestiondentreprise.analytics.dtos.DashboardResponse;
import org.example.plateformegestiondentreprise.analytics.dtos.MovementDay;
import org.example.plateformegestiondentreprise.analytics.dtos.OrderSummary;
import org.example.plateformegestiondentreprise.analytics.dtos.StockPosition;
import org.example.plateformegestiondentreprise.analytics.dtos.StockSnapshot;
import org.example.plateformegestiondentreprise.analytics.services.DashboardCache;
import org.example.plateformegestiondentreprise.analytics.services.DashboardService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class DashboardServiceTests {

    @Test
    void combinesCatalogueAndAvailableStockWithoutInventingData() {
        var active = new CatalogueProduct(1L, "PRD-001", "Clavier", "Périphériques", "ACTIVE");
        var unstocked = new CatalogueProduct(2L, "PRD-002", "Écran", "Écrans", "ACTIVE");
        var positions = List.of(
                new StockPosition(1, 1L, "PRD-001", 1, "Principal", 25, 2, 10),
                new StockPosition(2, 1L, "PRD-001", 2, "Secondaire", 10, 3, 5),
                new StockPosition(3, null, "LEGACY", 1, "Principal", 4, 0, 2));
        var day = new MovementDay(LocalDate.of(2026, 12, 22), 5, 2);
        var order = new OrderSummary(1, "CMD-001", "Client", "Clavier", 2, "CONFIRMED");
        var cache = mock(DashboardCache.class);
        when(cache.readDashboard()).thenReturn(Optional.empty());
        var service = new DashboardService(() -> List.of(active, unstocked),
                () -> new StockSnapshot(positions, List.of(day)), () -> List.of(order), cache);

        var result = service.readDashboard();
        assertThat(result.products()).hasSize(3);
        assertThat(result.products().get(0).quantity()).isEqualTo(30);
        assertThat(result.products().get(0).threshold()).isEqualTo(15);
        assertThat(result.products().get(1).positions()).isEmpty();
        assertThat(result.products().get(2).active()).isFalse();
        assertThat(result.movements()).containsExactly(day);
        assertThat(result.orders()).containsExactly(order);
        verify(cache).storeDashboard(eq(result), anyLong());
    }

    @Test
    void usesCacheForNormalReadsAndReloadsServicesForExplicitRefresh() {
        var previous = new DashboardResponse(List.of(), List.of(), List.of(), Instant.EPOCH);
        var cache = mock(DashboardCache.class);
        when(cache.readDashboard()).thenReturn(Optional.of(previous));
        var catalogue = mock(CatalogueClient.class);
        var stock = mock(StockClient.class);
        var commandes = mock(CommandeClient.class);
        var service = new DashboardService(catalogue, stock, commandes, cache);

        assertThat(service.readDashboard()).isEqualTo(previous);
        verifyNoInteractions(catalogue, stock, commandes);

        when(catalogue.findProducts()).thenReturn(List.of());
        when(stock.readDashboard()).thenReturn(new StockSnapshot(List.of(), List.of()));
        when(commandes.findOrders()).thenReturn(List.of());
        var fresh = service.refreshDashboard();

        assertThat(fresh.generatedAt()).isAfter(previous.generatedAt());
        verify(stock).readDashboard();
        verify(cache).storeDashboard(eq(fresh), anyLong());
    }
}
