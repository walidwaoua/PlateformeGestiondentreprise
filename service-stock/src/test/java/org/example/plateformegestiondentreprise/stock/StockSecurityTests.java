package org.example.plateformegestiondentreprise.stock;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@ActiveProfiles("local")
@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:9000/realms/smart-enterprise",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9000/realms/smart-enterprise/protocol/openid-connect/certs"
})
@AutoConfigureMockMvc
class StockSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void allowsPublicEndpointWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/stock/public/ping"))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsProtectedEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/stock/DEMO-001"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void blocksUserRoleOnAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/stock/admin/ping")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }
}
