package org.example.plateformegestiondentreprise.utilisateurs.dtos;

import java.time.Instant;

public record UserProfileResponse(
        String subjectId,
        String username,
        String email,
        String firstName,
        String lastName,
        Instant createdAt,
        Instant updatedAt) {
}
