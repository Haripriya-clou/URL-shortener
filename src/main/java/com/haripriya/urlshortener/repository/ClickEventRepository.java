package com.haripriya.urlshortener.repository;

import com.haripriya.urlshortener.entity.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for ClickEvent entity operations.
 */
public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

    /**
     * Finds click events for a specific URL mapping that fall between a date-time range.
     */
    @Query("SELECT c FROM ClickEvent c WHERE (c.urlMapping.shortCode = :code OR c.urlMapping.customAlias = :code) " +
           "AND c.clickedAt BETWEEN :from AND :to ORDER BY c.clickedAt DESC")
    List<ClickEvent> findClicksByCodeAndDateRange(
            @Param("code") String code,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    /**
     * Fetches the 10 most recent click events for a specific URL mapping ID.
     */
    @Query("SELECT c FROM ClickEvent c WHERE c.urlMapping.id = :urlMappingId ORDER BY c.clickedAt DESC")
    List<ClickEvent> findTop10ByUrlMappingIdOrderByClickedAtDesc(@Param("urlMappingId") Long urlMappingId);
}
