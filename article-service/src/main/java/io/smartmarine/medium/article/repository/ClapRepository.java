package io.smartmarine.medium.article.repository;

import io.smartmarine.medium.article.domain.Clap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClapRepository extends JpaRepository<Clap, UUID> {
    Optional<Clap> findByUserIdAndArticleId(UUID userId, UUID articleId);
}
