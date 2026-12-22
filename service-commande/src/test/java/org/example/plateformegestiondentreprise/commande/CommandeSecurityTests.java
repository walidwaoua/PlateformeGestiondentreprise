package org.example.plateformegestiondentreprise.commande;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.example.plateformegestiondentreprise.commande.dtos.VerificationCommandeResponse;
import org.example.plateformegestiondentreprise.commande.services.CommandeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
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
class CommandeSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommandeService commandeService;

    @Test
    void allowsPublicEndpointWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/commandes/public/ping"))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsVerificationWithoutToken() throws Exception {
        mockMvc.perform(post("/api/commandes/verification-stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"DEMO-001\",\"quantite\":2}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsVerificationForUserRole() throws Exception {
        when(commandeService.verifier(any())).thenReturn(new VerificationCommandeResponse("DEMO-001", 2, 25, true));

        mockMvc.perform(post("/api/commandes/verification-stock")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"DEMO-001\",\"quantite\":2}"))
                .andExpect(status().isOk());
    }
}
