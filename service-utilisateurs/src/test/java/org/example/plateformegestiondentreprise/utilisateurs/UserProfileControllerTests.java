package org.example.plateformegestiondentreprise.utilisateurs;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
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
                        .with(identity("subject-alice", "alice", "alice@example.com", "Alice", true))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("alice", "alice@example.com", "Alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subjectId").value("subject-alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(identity("subject-alice", "alice", "alice@example.com", "Alice", true))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("alice", "alice@example.com", "Alice")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/utilisateurs/me")
                        .with(identity("subject-alice", "alice", "alice@example.com", "Alice", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    void rejectsDuplicateEmailForDifferentUser() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(identity("subject-alpha", "alpha", "duplicate@example.com", "Alice", true))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("alpha", "duplicate@example.com", "Alice")))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(identity("subject-beta", "beta", "duplicate@example.com", "Bob", true))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("beta", "duplicate@example.com", "Bob")))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsProfileThatDoesNotMatchSignedIdentity() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(identity("subject-forged", "actual", "actual@example.com", "Alice", true))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("actual", "victim@example.com", "Alice")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/utilisateurs/me")
                        .with(identity("subject-forged", "actual", "actual@example.com", "Alice", true)))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsUnverifiedEmail() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(identity("subject-unverified", "unverified", "unverified@example.com", "Alice", false))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("unverified", "unverified@example.com", "Alice")))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsMissingSubjectEvenWithUsername() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(jwt().jwt(builder -> builder.claim("preferred_username", "alice")
                                        .claims(claims -> claims.remove("sub")))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("alice", "alice@example.com", "Alice")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsInvalidEmailFormat() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .with(identity("subject-invalid", "alpha", "alpha@example.com", "Alice", true))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("alpha", "invalid", "Alice")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsProvisionWithoutToken() throws Exception {
        mockMvc.perform(put("/api/utilisateurs/me/provision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload("alpha", "alpha@example.com", "Alice")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAdminSummaryForUserRole() throws Exception {
        mockMvc.perform(get("/api/utilisateurs/admin/summary")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    private JwtRequestPostProcessor identity(String subject, String username, String email, String firstName, boolean verified) {
        return jwt().jwt(builder -> builder.subject(subject)
                        .claim("preferred_username", username)
                        .claim("email", email)
                        .claim("given_name", firstName)
                        .claim("family_name", "Doe")
                        .claim("email_verified", verified))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    private String payload(String username, String email, String firstName) {
        return """
                {"username":"%s","email":"%s","firstName":"%s","lastName":"Doe"}
                """.formatted(username, email, firstName);
    }
}
