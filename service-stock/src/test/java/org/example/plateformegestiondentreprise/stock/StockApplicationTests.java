package org.example.plateformegestiondentreprise.stock;

import org.example.plateformegestiondentreprise.stock.services.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("local")
@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:9000/realms/smart-enterprise",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9000/realms/smart-enterprise/protocol/openid-connect/certs"
})
class StockApplicationTests {

    @Autowired
    private StockService stockService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void loadsStockFromTheLocalMigration() {
        assertThat(stockService.findBySku("demo-001").quantity()).isEqualTo(25);
    }

    @Test
    @Transactional
    void aggregatesAvailableStockAcrossWarehouses() {
        jdbcTemplate.update("UPDATE stocks SET reserved_quantity = 2 WHERE sku = 'DEMO-001'");
        jdbcTemplate.update("INSERT INTO warehouses (name) VALUES (?)", "Entrepôt secondaire");
        jdbcTemplate.update("""
                INSERT INTO stocks (sku, warehouse_id, quantity, reserved_quantity)
                SELECT 'DEMO-001', id, 10, 3 FROM warehouses WHERE name = ?
                """, "Entrepôt secondaire");

        assertThat(stockService.findBySku("demo-001").quantity()).isEqualTo(30);
    }
}
