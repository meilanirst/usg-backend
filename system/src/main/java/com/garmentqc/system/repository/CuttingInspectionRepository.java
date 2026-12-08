
package com.garmentqc.system.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.garmentqc.system.model.CuttingInspection;

public interface CuttingInspectionRepository extends JpaRepository<CuttingInspection, String> {

    List<CuttingInspection> findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(Instant start, Instant end);

    List<CuttingInspection> findBySubmittedById(String submittedById);

    Page<CuttingInspection> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    Page<CuttingInspection> findBySubmittedByIdOrderByCreatedAtDescIdDesc(String submittedById, Pageable pageable);

    @Query(value = """
            SELECT ci
            FROM CuttingInspection ci
            WHERE ci.submittedBy.id = :userId
            AND (
                (:buyer = '' AND :style = '')
                OR EXISTS (
                    SELECT item.id
                    FROM CuttingInspectionItem item
                    JOIN item.style s
                    JOIN s.buyer b
                    WHERE item.cuttingInspection = ci
                    AND (:buyer = '' OR LOWER(b.name) LIKE LOWER(CONCAT('%', :buyer, '%')))
                    AND (:style = '' OR LOWER(s.styleCode) LIKE LOWER(CONCAT('%', :style, '%')))
                )
            )
            """, countQuery = """
            SELECT COUNT(ci)
            FROM CuttingInspection ci
            WHERE ci.submittedBy.id = :userId
            AND (
                (:buyer = '' AND :style = '')
                OR EXISTS (
                    SELECT item.id
                    FROM CuttingInspectionItem item
                    JOIN item.style s
                    JOIN s.buyer b
                    WHERE item.cuttingInspection = ci
                    AND (:buyer = '' OR LOWER(b.name) LIKE LOWER(CONCAT('%', :buyer, '%')))
                    AND (:style = '' OR LOWER(s.styleCode) LIKE LOWER(CONCAT('%', :style, '%')))
                )
            )
            """)
    Page<CuttingInspection> findFilteredByUser(
            @Param("userId") String userId,
            @Param("buyer") String buyer,
            @Param("style") String style,
            Pageable pageable);

    @Query(value = """
            SELECT ci
            FROM CuttingInspection ci
            WHERE (
                (:buyer = '' AND :style = '')
                OR EXISTS (
                    SELECT item.id
                    FROM CuttingInspectionItem item
                    JOIN item.style s
                    JOIN s.buyer b
                    WHERE item.cuttingInspection = ci
                    AND (:buyer = '' OR LOWER(b.name) LIKE LOWER(CONCAT('%', :buyer, '%')))
                    AND (:style = '' OR LOWER(s.styleCode) LIKE LOWER(CONCAT('%', :style, '%')))
                )
            )
            """, countQuery = """
            SELECT COUNT(ci)
            FROM CuttingInspection ci
            WHERE (
                (:buyer = '' AND :style = '')
                OR EXISTS (
                    SELECT item.id
                    FROM CuttingInspectionItem item
                    JOIN item.style s
                    JOIN s.buyer b
                    WHERE item.cuttingInspection = ci
                    AND (:buyer = '' OR LOWER(b.name) LIKE LOWER(CONCAT('%', :buyer, '%')))
                    AND (:style = '' OR LOWER(s.styleCode) LIKE LOWER(CONCAT('%', :style, '%')))
                )
            )
            """)
    Page<CuttingInspection> findFiltered(
            @Param("buyer") String buyer,
            @Param("style") String style,
            Pageable pageable);
}
