package org.example.plateformegestiondentreprise.utilisateurs.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserProfileUpsertRequest(
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Email @Size(max = 180) String email,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName) {
}
