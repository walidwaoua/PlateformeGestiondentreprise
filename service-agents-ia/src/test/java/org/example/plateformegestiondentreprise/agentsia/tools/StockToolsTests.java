package org.example.plateformegestiondentreprise.agentsia.tools;

import feign.FeignException;
import java.util.List;
import java.util.Map;

import org.example.plateformegestiondentreprise.agentsia.clients.StockClient;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockAlert;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockLocation;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockPosition;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockResponse;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockSnapshot;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class StockToolsTests {

    private static final String AUTHORIZATION = "Bearer test-token";
    private final ToolContext context = new ToolContext(Map.of(StockTools.AUTHORIZATION_CONTEXT, AUTHORIZATION));
    private final StockClient stock = mock(StockClient.class);
    private final StockTools tools = new StockTools(stock);

    @Test
    void consultsRealAvailableStockWithUserToken() {
        when(stock.getStock("DEMO-001", AUTHORIZATION)).thenReturn(new StockResponse("DEMO-001", 23));

        assertThat(tools.consulterStock(" demo-001 ", context)).containsEntry("availableQuantity", 23);
        verify(stock).getStock("DEMO-001", AUTHORIZATION);
    }

    @Test
    void aggregatesAlertsAcrossWarehousesAndExcludesNormalStock() {
        when(stock.readDashboard(AUTHORIZATION)).thenReturn(new StockSnapshot(List.of(
                new StockPosition(1, 1L, "DEMO-001", 1, "Principal", 5, 5, 8),
                new StockPosition(2, 1L, "DEMO-001", 2, "Secondaire", 1, 1, 2),
                new StockPosition(3, 2L, "DEMO-002", 1, "Principal", 25, 5, 8))));

        assertThat(tools.listerStocksCritiques(context)).containsEntry("alerts",
                List.of(new StockAlert("DEMO-001", 0, 10, "RUPTURE")));
    }

    @Test
    void returnsWarehouseAndAvailableQuantityForRequestedSku() {
        when(stock.readDashboard(AUTHORIZATION)).thenReturn(new StockSnapshot(List.of(
                new StockPosition(1, 1L, "DEMO-001", 1, "Principal", 25, 2, 8),
                new StockPosition(2, 2L, "DEMO-002", 2, "Secondaire", 10, 0, 2))));

        assertThat(tools.localiserStock("demo-001", context)).containsEntry("locations",
                List.of(new StockLocation("Principal", 23, 2, 8)));
    }

    @Test
    void distinguishesUnknownStockFromZeroStock() {
        when(stock.getStock("UNKNOWN", AUTHORIZATION)).thenThrow(mock(FeignException.NotFound.class));

        assertThat(tools.consulterStock("UNKNOWN", context)).containsEntry("found", false)
                .doesNotContainKey("availableQuantity");
    }

    @Test
    void rejectsToolCallsWithoutAuthenticatedContext() {
        assertThatThrownBy(() -> tools.consulterStock("DEMO-001", new ToolContext(Map.of())))
                .isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(stock);
    }
}
