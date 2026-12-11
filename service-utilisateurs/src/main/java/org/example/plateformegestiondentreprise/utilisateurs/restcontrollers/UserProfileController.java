package org.example.plateformegestiondentreprise.utilisateurs.restcontrollers;

import org.example.plateformegestiondentreprise.utilisateurs.dtos.AdminProfileSummaryResponse;
import org.example.plateformegestiondentreprise.utilisateurs.dtos.UserProfileResponse;
import org.example.plateformegestiondentreprise.utilisateurs.dtos.UserProfileUpsertRequest;
import org.example.plateformegestiondentreprise.utilisateurs.services.UserProfileService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/api/utilisateurs")
public class UserProfileController {

    private final UserProfileService service;

    public UserProfileController(UserProfileService service) {
        this.service = service;
    }

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "utilisateurs-public-ok";
    }

    @GetMapping("/admin/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public AdminProfileSummaryResponse adminSummary() {
        return service.getAdminSummary();
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public UserProfileResponse currentUser(@AuthenticationPrincipal Jwt jwt) {
        return service.findCurrentUser(jwt);
    }

    @PutMapping("/me/provision")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public UserProfileResponse provision(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UserProfileUpsertRequest request) {
        return service.provisionCurrentUser(jwt, request);
    }
}
