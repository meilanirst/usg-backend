
package com.garmentqc.system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.garmentqc.system.dto.InlineInspectionListResponse;
import com.garmentqc.system.enums.InlineInspectionPurpose;
import com.garmentqc.system.model.InlineInspection;

import java.time.LocalDate;

public interface InlineInspectionRepository extends JpaRepository<InlineInspection, String> {

    @EntityGraph(attributePaths = {
            "line",
            "buyer",
            "style",
            "styleColor",
            "productionStatus"
    })
    Optional<InlineInspection> findWithDetailsById(String id);

    @Query("""
                SELECT ia FROM InlineAccessory ia
                JOIN FETCH ia.accessory a
                WHERE ia.inlineInspection.id = :inspectionId
            """)
    List<com.garmentqc.system.model.InlineAccessory> findAccessoriesByInspectionId(
            @Param("inspectionId") String inspectionId);

    @Query("""
                SELECT iwc FROM InlineWorkmanshipComment iwc
                JOIN FETCH iwc.defectType dt
                LEFT JOIN FETCH dt.defectArea
                WHERE iwc.inlineInspection.id = :inspectionId
            """)
    List<com.garmentqc.system.model.InlineWorkmanshipComment> findCommentsByInspectionId(
            @Param("inspectionId") String inspectionId);

    @Query(value = """
                    SELECT new com.garmentqc.system.dto.InlineInspectionListResponse(
                        ii.id,
                        ii.inspectionDate,
                        ii.purpose,
                        l.id,
                        l.name,
                        l.section,
                        b.id,
                        b.name,
                        s.id,
                        s.styleCode,
                        sc.id,
                        sc.colorName,
                        ii.qtyOrder,
                        ii.totalQtyInspect,
                        ii.inspectionResult,
                        ii.inspector,
                        ii.createdAt,
                        ii.updatedAt
                    )
                    FROM InlineInspection ii
                    JOIN ii.line l
                    JOIN ii.buyer b
                    JOIN ii.style s
                    JOIN ii.styleColor sc
            WHERE
                (CAST(:startDate AS date) IS NULL
                    OR ii.inspectionDate >= :startDate)

                AND (CAST(:endDate AS date) IS NULL
                    OR ii.inspectionDate <= :endDate)

                AND (CAST(:purpose AS string) IS NULL
                    OR ii.purpose = :purpose)

                AND (CAST(:lineId AS string) IS NULL
                    OR l.id = :lineId)

                AND (CAST(:buyerId AS string) IS NULL
                    OR b.id = :buyerId)

                AND (CAST(:createdById AS string) IS NULL
                    OR ii.createdBy.id = :createdById)

                AND (
                    CAST(:keyword AS string) IS NULL
                    OR LOWER(s.styleCode) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                    OR LOWER(sc.colorName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                    OR LOWER(l.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                    OR LOWER(b.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                    OR LOWER(COALESCE(ii.specialProcess, '')) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                )
                    """, countQuery = """
            SELECT COUNT(ii)
            FROM InlineInspection ii
            JOIN ii.line l
            JOIN ii.buyer b
            JOIN ii.style s
            JOIN ii.styleColor sc
            WHERE
                (:startDate IS NULL OR ii.inspectionDate >= :startDate)
                AND (:endDate IS NULL OR ii.inspectionDate <= :endDate)
                AND (:purpose IS NULL OR ii.purpose = :purpose)
                AND (:lineId IS NULL OR l.id = :lineId)
                AND (:buyerId IS NULL OR b.id = :buyerId)
                AND (
                    :createdById IS NULL
                    OR ii.createdBy.id = :createdById
                )
                AND (
                    CAST(:keyword AS string) IS NULL
                    OR LOWER(s.styleCode) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                    OR LOWER(sc.colorName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                    OR LOWER(l.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                    OR LOWER(b.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                    OR LOWER(COALESCE(ii.specialProcess, '')) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                )
            """)
    Page<InlineInspectionListResponse> findFiltered(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("purpose") InlineInspectionPurpose purpose,
            @Param("lineId") String lineId,
            @Param("buyerId") String buyerId,
            @Param("keyword") String keyword,
            @Param("createdById") String createdById,
            Pageable pageable);
}
