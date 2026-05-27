package io.smartmarine.medium.user.repository;

import io.smartmarine.medium.user.domain.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {
    Optional<Profile> findByUsernameIgnoreCase(String username);
}
