package org.example.plateformegestiondentreprise.utilisateurs.services;

import java.util.Locale;

import org.example.plateformegestiondentreprise.utilisateurs.dtos.AdminProfileSummaryResponse;
import org.example.plateformegestiondentreprise.utilisateurs.dtos.UserProfileResponse;
import org.example.plateformegestiondentreprise.utilisateurs.dtos.UserProfileUpsertRequest;
import org.example.plateformegestiondentreprise.utilisateurs.entities.UserProfile;
import org.example.plateformegestiondentreprise.utilisateurs.exceptions.DuplicateProfileException;
import org.example.plateformegestiondentreprise.utilisateurs.repositories.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserProfileService {

    private final UserProfileRepository repository;

    public UserProfileService(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UserProfileResponse provisionCurrentUser(Jwt jwt, UserProfileUpsertRequest request) {
        String subjectId = requiredClaim(jwt, "sub");
        String normalizedUsername = requiredClaim(jwt, "preferred_username").trim();
        String normalizedEmail = requiredClaim(jwt, "email").trim().toLowerCase(Locale.ROOT);
        String firstName = requiredClaim(jwt, "given_name").trim();
        String lastName = requiredClaim(jwt, "family_name").trim();

        if (!Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Email verification is required");
        }
        if (!normalizedUsername.equals(request.username().trim())
                || !normalizedEmail.equals(request.email().trim().toLowerCase(Locale.ROOT))
                || !firstName.equals(request.firstName().trim())
                || !lastName.equals(request.lastName().trim())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Profile does not match the authenticated identity");
        }

        if (repository.existsByUsernameIgnoreCaseAndSubjectIdNot(normalizedUsername, subjectId)) {
            throw new DuplicateProfileException("Username is already used by another account");
        }
        if (repository.existsByEmailIgnoreCaseAndSubjectIdNot(normalizedEmail, subjectId)) {
            throw new DuplicateProfileException("Email is already used by another account");
        }

        UserProfile profile = repository.findBySubjectId(subjectId)
                .orElseGet(() -> new UserProfile(
                        subjectId,
                        normalizedUsername,
                        normalizedEmail,
                        firstName,
                        lastName));

        profile.setUsername(normalizedUsername);
        profile.setEmail(normalizedEmail);
        profile.setFirstName(firstName);
        profile.setLastName(lastName);

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse findCurrentUser(Jwt jwt) {
        String subjectId = requiredClaim(jwt, "sub");
        UserProfile profile = repository.findBySubjectId(subjectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No profile found for current user"));
        return toResponse(profile);
    }

    @Transactional(readOnly = true)
    public AdminProfileSummaryResponse getAdminSummary() {
        return new AdminProfileSummaryResponse(repository.count());
    }

    private UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.getSubjectId(),
                profile.getUsername(),
                profile.getEmail(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getCreatedAt(),
                profile.getUpdatedAt());
    }

    private String requiredClaim(Jwt jwt, String claimName) {
        String claim = jwt.getClaimAsString(claimName);
        if (claim == null || claim.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing required identity claim: " + claimName);
        }
        return claim;
    }
}
