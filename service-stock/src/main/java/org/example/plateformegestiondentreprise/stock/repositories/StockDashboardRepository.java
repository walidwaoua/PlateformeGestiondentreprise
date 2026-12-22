package org.example.plateformegestiondentreprise.stock.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.example.plateformegestiondentreprise.stock.dtos.StockMovementDayResponse;
import org.example.plateformegestiondentreprise.stock.dtos.StockPositionResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StockDashboardRepository {

    private final JdbcTemplate jdbc;

    public StockDashboardRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<StockPositionResponse> findPositions() {
        return jdbc.query("""
                SELECT s.id, s.product_id, s.sku, s.warehouse_id, w.name AS warehouse_name,
                       s.quantity, s.reserved_quantity, s.min_quantity
                FROM stocks s
                JOIN warehouses w ON w.id = s.warehouse_id
                ORDER BY s.sku, w.name, s.id
                """, (row, index) -> new StockPositionResponse(row.getLong("id"),
                row.getObject("product_id", Long.class), row.getString("sku"), row.getLong("warehouse_id"),
                row.getString("warehouse_name"), row.getInt("quantity"),
                row.getInt("reserved_quantity"), row.getInt("min_quantity")));
    }

    public List<StockMovementDayResponse> findMovements(LocalDate from, LocalDate to) {
        return jdbc.query("""
                SELECT CAST(created_at AS DATE) AS movement_date,
                       SUM(CASE WHEN type IN ('IN', 'RETURN') THEN quantity ELSE 0 END) AS incoming,
                       SUM(CASE WHEN type = 'OUT' THEN quantity ELSE 0 END) AS outgoing
                FROM stock_movements
                WHERE created_at >= ? AND created_at < ?
                GROUP BY CAST(created_at AS DATE)
                ORDER BY movement_date
                """, (row, index) -> new StockMovementDayResponse(row.getObject("movement_date", LocalDate.class),
                row.getLong("incoming"), row.getLong("outgoing")), from.atStartOfDay(), to.atStartOfDay());
    }

    public void recordEntry(long stockId, int quantity, LocalDateTime createdAt, String actor) {
        jdbc.update("""
                INSERT INTO stock_movements (stock_id, type, quantity, reference_id, reason, created_at)
                VALUES (?, 'IN', ?, ?, 'Entrée de stock', ?)
                """, stockId, quantity, actor, createdAt);
    }
}
