package org.example.plateformegestiondentreprise.analytics;

import java.time.LocalDate;
import java.util.List;

import org.example.plateformegestiondentreprise.analytics.dtos.CatalogueProduct;
import org.example.plateformegestiondentreprise.analytics.dtos.MovementDay;
import org.example.plateformegestiondentreprise.analytics.dtos.OrderSummary;
import org.example.plateformegestiondentreprise.analytics.dtos.StockPosition;
import org.example.plateformegestiondentreprise.analytics.dtos.StockSnapshot;
import org.example.plateformegestiondentreprise.analytics.services.DashboardService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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
        var service = new DashboardService(() -> List.of(active, unstocked),
                () -> new StockSnapshot(positions, List.of(day)), () -> List.of(order));

        var result = service.readDashboard();
        assertThat(result.products()).hasSize(3);
        assertThat(result.products().get(0).quantity()).isEqualTo(30);
        assertThat(result.products().get(0).threshold()).isEqualTo(15);
        assertThat(result.products().get(1).positions()).isEmpty();
        assertThat(result.products().get(2).active()).isFalse();
        assertThat(result.movements()).containsExactly(day);
        assertThat(result.orders()).containsExactly(order);
    }
}
