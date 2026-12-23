package org.example.plateformegestiondentreprise.agentsia;

import org.example.plateformegestiondentreprise.agentsia.agents.StockAgent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.ai.model.chat=none",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9000/realms/smart-enterprise/protocol/openid-connect/certs"
})
@ActiveProfiles("local")
class StockAgentApplicationTests {

    @Autowired
    private StockAgent agent;

    @Test
    void startsWithoutAnApiKeyAndReturnsClearUnavailableStatus() {
        assertThatThrownBy(() -> agent.ask("Quel est le stock de DEMO-001 ?", "test-token"))
                .isInstanceOfSatisfying(ResponseStatusException.class, error ->
                        org.assertj.core.api.Assertions.assertThat(error.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE));
    }
}
