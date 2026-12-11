package org.example.plateformegestiondentreprise.utilisateurs;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class UserProfileControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void provisionsProfileForAuthenticatedUser() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "subject-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"email\":\"alice@example.com\",\"firstName\":\"Alice\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsDuplicateEmailForDifferentUser() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "subject-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alpha\",\"email\":\"duplicate@example.com\",\"firstName\":\"Alice\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "subject-2"))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"beta\",\"email\":\"duplicate@example.com\",\"firstName\":\"Bob\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidEmailFormat() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", "subject-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alpha\",\"email\":\"invalid\",\"firstName\":\"Alice\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsProvisionWithoutToken() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alpha\",\"email\":\"alpha@example.com\",\"firstName\":\"Alice\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAdminSummaryForUserRole() throws Exception {
        mockMvc.perform(get("/api/utilisateurs/admin/summary")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }
}
