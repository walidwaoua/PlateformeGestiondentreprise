package org.example.plateformegestiondentreprise.utilisateurs.repositories;

import java.util.Optional;

import org.example.plateformegestiondentreprise.utilisateurs.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findBySubjectId(String subjectId);

    boolean existsByUsernameIgnoreCaseAndSubjectIdNot(String username, String subjectId);

    boolean existsByEmailIgnoreCaseAndSubjectIdNot(String email, String subjectId);
}
