package org.example.plateformegestiondentreprise.commande.repositories;

import java.util.List;
import org.example.plateformegestiondentreprise.commande.dtos.OrderSummaryResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OrderQueryRepository {

    private final JdbcTemplate jdbc;

    public OrderQueryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<OrderSummaryResponse> findOrders() {
        return jdbc.query("""
                SELECT o.id, o.order_number, COALESCE(NULLIF(c.company_name, ''), c.name) AS customer,
                       COUNT(oi.id) AS item_count, MIN(oi.product_name) AS product,
                       COALESCE(SUM(oi.quantity), 0) AS quantity, o.status, o.created_at
                FROM orders o
                JOIN customers c ON c.id = o.customer_id
                LEFT JOIN order_items oi ON oi.order_id = o.id
                GROUP BY o.id, o.order_number, c.company_name, c.name, o.status, o.created_at
                ORDER BY o.created_at DESC, o.id DESC
                """, (row, index) -> {
            long itemCount = row.getLong("item_count");
            String product = itemCount == 0 ? "Aucun article" :
                    itemCount == 1 ? row.getString("product") : itemCount + " articles";
            return new OrderSummaryResponse(row.getLong("id"), row.getString("order_number"),
                    row.getString("customer"), product, row.getLong("quantity"), row.getString("status"));
        });
    }
}
