package org.example.plateformegestiondentreprise.catalogue.repositories;

import java.util.List;
import org.example.plateformegestiondentreprise.catalogue.dtos.CatalogueProductResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class CatalogueQueryRepository {

    private final JdbcTemplate jdbc;

    public CatalogueQueryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<CatalogueProductResponse> findProducts() {
        return jdbc.query("""
                SELECT p.id, p.sku, p.name, COALESCE(c.name, 'Sans catégorie') AS category, p.status
                FROM products p
                LEFT JOIN categories c ON c.id = p.category_id
                ORDER BY p.name, p.sku
                """, (row, index) -> new CatalogueProductResponse(row.getLong("id"), row.getString("sku"),
                row.getString("name"), row.getString("category"), row.getString("status")));
    }
}
