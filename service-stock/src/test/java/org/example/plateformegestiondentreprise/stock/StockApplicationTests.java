package org.example.plateformegestiondentreprise.stock;

import org.example.plateformegestiondentreprise.stock.services.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("local")
@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false"
})
class StockApplicationTests {

    @Autowired
    private StockService stockService;

    @Test
    void loadsStockFromTheLocalMigration() {
        assertThat(stockService.findBySku("demo-001").quantity()).isEqualTo(25);
    }
}
