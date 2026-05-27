package io.smartmarine.medium.user.repository;

import io.smartmarine.medium.user.domain.Follow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface FollowRepository extends JpaRepository<Follow, UUID> {
    boolean existsByFollowerIdAndFolloweeId(UUID followerId, UUID followeeId);
    void deleteByFollowerIdAndFolloweeId(UUID followerId, UUID followeeId);
    Page<Follow> findByFolloweeId(UUID followeeId, Pageable pageable);
    Page<Follow> findByFollowerId(UUID followerId, Pageable pageable);
    List<Follow> findByFollowerId(UUID followerId);
    long countByFollowerId(UUID followerId);
    long countByFolloweeId(UUID followeeId);

    /** Followers of a user, filtered by username/displayName/bio substring. */
    @Query("""
        select f from Follow f, Profile p
        where f.followeeId = :followeeId
          and p.userId = f.followerId
          and (:q is null or :q = ''
               or lower(p.username) like lower(concat('%', :q, '%'))
               or lower(coalesce(p.displayName, '')) like lower(concat('%', :q, '%')))
        """)
    Page<Follow> findFollowersFiltered(@Param("followeeId") UUID followeeId,
                                       @Param("q") String q, Pageable pageable);

    @Query("""
        select f from Follow f, Profile p
        where f.followerId = :followerId
          and p.userId = f.followeeId
          and (:q is null or :q = ''
               or lower(p.username) like lower(concat('%', :q, '%'))
               or lower(coalesce(p.displayName, '')) like lower(concat('%', :q, '%')))
        """)
    Page<Follow> findFollowingFiltered(@Param("followerId") UUID followerId,
                                       @Param("q") String q, Pageable pageable);
}
