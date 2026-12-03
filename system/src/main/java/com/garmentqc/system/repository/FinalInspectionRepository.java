
package com.garmentqc.system.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.garmentqc.system.enums.FinalInspectionPurpose;
import com.garmentqc.system.enums.FinalInspectionResult;
import com.garmentqc.system.model.FinalInspection;
import com.garmentqc.system.model.FinalInspectionStyle;

public interface FinalInspectionRepository extends JpaRepository<FinalInspection, String> {

    boolean existsByPoNumberAndPurpose(String poNumber, FinalInspectionPurpose purpose);

    boolean existsByPoNumberAndPurposeAndIdNot(String poNumber, FinalInspectionPurpose purpose, String id);

    List<FinalInspection> findByInspectionDateBetween(LocalDate startDate, LocalDate endDate);

    @Override
    @EntityGraph(attributePaths = { "buyer" })
    Page<FinalInspection> findAll(Pageable pageable);

    @Query("""
                SELECT fi.purpose
                FROM FinalInspection fi
                WHERE fi.poNumber = :poNumber
            """)
    List<FinalInspectionPurpose> findPurposesByPoNumber(@Param("poNumber") String poNumber);

    @Query("""
                SELECT fi
                FROM FinalInspection fi
                LEFT JOIN FETCH fi.buyer
                WHERE fi.id = :id
            """)
    Optional<FinalInspection> findDetailById(@Param("id") String id);

    @Query("""
                SELECT DISTINCT fis
                FROM FinalInspectionStyle fis
                LEFT JOIN FETCH fis.style
                WHERE fis.finalInspection.id = :inspectionId
                ORDER BY fis.sortOrder
            """)
    List<FinalInspectionStyle> findByInspectionIdWithStyle(@Param("inspectionId") String inspectionId);

    @Query("""
                SELECT DISTINCT fi
                FROM FinalInspection fi
                LEFT JOIN FETCH fi.styles fis
                LEFT JOIN FETCH fis.style
                WHERE fi.id = :id
            """)
    Optional<FinalInspection> findWithStylesById(@Param("id") String id);

    @Query("""
                SELECT DISTINCT fis
                FROM FinalInspectionStyle fis
                LEFT JOIN FETCH fis.colors color
                LEFT JOIN FETCH color.styleColor
                WHERE fis.finalInspection.id = :id
            """)
    List<FinalInspectionStyle> findStylesWithColorsByInspectionId(@Param("id") String id);

    @Query("""
                SELECT DISTINCT fi
                FROM FinalInspection fi
                LEFT JOIN FETCH fi.accessories fia
                LEFT JOIN FETCH fia.accessory
                WHERE fi.id = :id
            """)
    Optional<FinalInspection> findWithAccessoriesById(@Param("id") String id);

    @Query("""
                SELECT DISTINCT fi
                FROM FinalInspection fi
                LEFT JOIN FETCH fi.defects fid
                LEFT JOIN FETCH fid.defectType dt
                LEFT JOIN FETCH dt.defectArea
                WHERE fi.id = :id
            """)
    Optional<FinalInspection> findWithDefectsById(@Param("id") String id);

    List<FinalInspection> findByCreatedBy_Id(String createdById);

    List<FinalInspection> findByInspectionDateBetweenAndCreatedBy_Id(LocalDate startDate, LocalDate endDate,
            String createdById);

    @Query("""
                SELECT fi.purpose
                FROM FinalInspection fi
                WHERE fi.poNumber = :poNumber
                  AND fi.createdBy.id = :createdById
            """)
    List<FinalInspectionPurpose> findPurposesByPoNumberAndCreatedById(@Param("poNumber") String poNumber,
            @Param("createdById") String createdById);

    @EntityGraph(attributePaths = { "buyer" })
    @Query(value = """
            SELECT DISTINCT fi
            FROM FinalInspection fi
            LEFT JOIN fi.buyer b
            WHERE
                (:startDate IS NULL OR fi.inspectionDate >= :startDate)
                AND (:endDate IS NULL OR fi.inspectionDate <= :endDate)
                AND (:purpose IS NULL OR fi.purpose = :purpose)
                AND (:buyerId IS NULL OR b.id = :buyerId)
                AND (
                    :poNumber = ''
                    OR LOWER(COALESCE(fi.poNumber, ''))
                        LIKE CONCAT('%', :poNumber, '%')
                )
                AND (
                    :inspectionResult IS NULL
                    OR fi.inspectionResult = :inspectionResult
                )
                AND (
                    :keyword = ''
                    OR LOWER(COALESCE(fi.poNumber, ''))
                        LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(b.name, ''))
                        LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(fi.contentFabric, ''))
                        LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR EXISTS (
                        SELECT 1
                        FROM FinalInspectionStyle fis
                        JOIN fis.style s
                        WHERE fis.finalInspection = fi
                        AND LOWER(s.styleCode)
                            LIKE LOWER(CONCAT('%', :keyword, '%'))
                    )
                    OR EXISTS (
                        SELECT 1
                        FROM FinalInspectionStyle fis
                        JOIN fis.colors fic
                        JOIN fic.styleColor sc
                        WHERE fis.finalInspection = fi
                        AND LOWER(sc.colorName)
                            LIKE LOWER(CONCAT('%', :keyword, '%'))
                    )
                )
                AND (
                    :createdById IS NULL
                    OR fi.createdBy.id = :createdById
                )
            """, countQuery = """
            SELECT COUNT(DISTINCT fi.id)
            FROM FinalInspection fi
            LEFT JOIN fi.buyer b
            WHERE
                (:startDate IS NULL OR fi.inspectionDate >= :startDate)
                AND (:endDate IS NULL OR fi.inspectionDate <= :endDate)
                AND (:purpose IS NULL OR fi.purpose = :purpose)
                AND (:buyerId IS NULL OR b.id = :buyerId)
                AND (
                    :poNumber = ''
                    OR LOWER(COALESCE(fi.poNumber, ''))
                        LIKE CONCAT('%', :poNumber, '%')
                )
                AND (
                    :inspectionResult IS NULL
                    OR fi.inspectionResult = :inspectionResult
                )
                AND (
                    :keyword = ''
                    OR LOWER(COALESCE(fi.poNumber, ''))
                        LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(b.name, ''))
                        LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(COALESCE(fi.contentFabric, ''))
                        LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR EXISTS (
                        SELECT 1
                        FROM FinalInspectionStyle fis
                        JOIN fis.style s
                        WHERE fis.finalInspection = fi
                        AND LOWER(s.styleCode)
                            LIKE LOWER(CONCAT('%', :keyword, '%'))
                    )
                    OR EXISTS (
                        SELECT 1
                        FROM FinalInspectionStyle fis
                        JOIN fis.colors fic
                        JOIN fic.styleColor sc
                        WHERE fis.finalInspection = fi
                        AND LOWER(sc.colorName)
                            LIKE LOWER(CONCAT('%', :keyword, '%'))
                    )
                )
                AND (
                    :createdById IS NULL
                    OR fi.createdBy.id = :createdById
                )
            """)
    Page<FinalInspection> findFiltered(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
            @Param("purpose") FinalInspectionPurpose purpose, @Param("buyerId") String buyerId,
            @Param("poNumber") String poNumber, @Param("inspectionResult") FinalInspectionResult inspectionResult,
            @Param("keyword") String keyword, @Param("createdById") String createdById, Pageable pageable);
}