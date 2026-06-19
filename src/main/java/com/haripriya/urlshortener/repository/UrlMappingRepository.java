package com.haripriya.urlshortener.repository;

import com.haripriya.urlshortener.entity.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Repository interface for UrlMapping entity operations.
 */
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

    /**
     * Find a URL mapping by its generated 6-character short code.
     */
    Optional<UrlMapping> findByShortCode(String shortCode);

    /**
     * Find a URL mapping by its custom alias.
     */
    Optional<UrlMapping> findByCustomAlias(String customAlias);

    /**
     * Check if a short code already exists in the system.
     */
    boolean existsByShortCode(String shortCode);

    /**
     * Check if a custom alias already exists in the system.
     */
    boolean existsByCustomAlias(String customAlias);

    /**
     * Atomically increments the total redirect clicks count for a matching short code or custom alias.
     * Use clearAutomatically = true to clear the persistence context and keep it synchronized.
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE UrlMapping u SET u.totalClicks = u.totalClicks + 1 WHERE u.shortCode = :code OR u.customAlias = :code")
    int incrementClicks(@Param("code") String code);
}
