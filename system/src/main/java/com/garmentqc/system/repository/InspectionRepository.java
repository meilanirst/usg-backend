
package com.garmentqc.system.repository;

import com.garmentqc.system.dto.InspectionListResponse;
import com.garmentqc.system.enums.Section;
import com.garmentqc.system.model.Inspection;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InspectionRepository extends JpaRepository<Inspection, String> {

        List<Inspection> findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(Instant start, Instant end);

        List<Inspection> findBySubmittedBy_IdAndCreatedAtBetween(String userId, Instant start, Instant end);

        boolean existsByLine_IdAndInspectionTimeSlotAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(String lineId,
                        String inspectionTimeSlot, Instant start, Instant end);

        List<Inspection> findBySubmittedBy_IdInAndCreatedAtBetween(List<String> userIds, Instant start, Instant end);

        interface HourlyLineAggregateProjection {
                String getLineId();

                String getLineName();

                Double getHour();

                Long getTotalInspections();

                Long getActualQuantity();
        }

        interface HourlyAggregateProjection {
                Double getHour();

                Long getTotalInspections();

                Long getActualQuantity();
        }

        @Query(value = """
                        SELECT i.id
                        FROM Inspection i
                        WHERE i.line.section = :section
                        ORDER BY i.createdAt DESC, i.id DESC
                        """, countQuery = """
                        SELECT COUNT(i.id)
                        FROM Inspection i
                        WHERE i.line.section = :section
                        """)
        Page<String> findIdsByLine_Section(@Param("section") Section section, Pageable pageable);

        @Query(value = """
                        SELECT i.id
                        FROM Inspection i
                        WHERE i.submittedBy.id = :userId
                        ORDER BY i.createdAt DESC, i.id DESC
                        """, countQuery = """
                        SELECT COUNT(i.id)
                        FROM Inspection i
                        WHERE i.submittedBy.id = :userId
                        """)
        Page<String> findIdsBySubmittedBy_Id(@Param("userId") String userId, Pageable pageable);

        @Query(value = """
                        SELECT i.id
                        FROM Inspection i
                        WHERE i.submittedBy.id = :userId
                          AND i.line.section = :section
                        ORDER BY i.createdAt DESC, i.id DESC
                        """, countQuery = """
                        SELECT COUNT(i.id)
                        FROM Inspection i
                        WHERE i.submittedBy.id = :userId
                          AND i.line.section = :section
                        """)
        Page<String> findIdsBySubmittedBy_IdAndLine_Section(@Param("userId") String userId,
                        @Param("section") Section section,
                        Pageable pageable);

        @Query("""
                        SELECT i.line.id AS lineId,
                               i.line.name AS lineName,
                               COUNT(i.id) AS totalInspections,
                               COALESCE(SUM(i.inspectQuantity), 0) AS actualQuantity
                        FROM Inspection i
                        WHERE i.createdAt >= :start
                          AND i.createdAt < :end
                          AND i.line.section = :section
                        GROUP BY i.line.id, i.line.name
                        """)
        List<LineInspectionTotalProjection> findLineInspectionTotals(@Param("start") Instant start,
                        @Param("end") Instant end,
                        @Param("section") Section section);

        @Query("""
                        SELECT i
                        FROM Inspection i
                        JOIN FETCH i.line l
                        WHERE i.createdAt >= :start
                          AND i.createdAt < :end
                        """)
        List<Inspection> findDashboardTrendInspections(@Param("start") Instant start, @Param("end") Instant end);

        @Query("""
                        SELECT DISTINCT i
                        FROM Inspection i
                        JOIN FETCH i.line l
                        LEFT JOIN FETCH i.inspectionDefects d
                        LEFT JOIN FETCH d.defectType dt
                        LEFT JOIN FETCH dt.defectArea da
                        WHERE i.createdAt >= :start
                          AND i.createdAt < :end
                        """)
        List<Inspection> findDashboardInspections(@Param("start") Instant start, @Param("end") Instant end);

        @Query("""
                        SELECT DISTINCT b.name
                        FROM Buyer b
                        WHERE LOWER(b.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        ORDER BY b.name ASC
                        """)
        List<String> searchBuyers(@Param("keyword") String keyword);

        @Query("""
                        SELECT DISTINCT s.styleCode
                        FROM Style s
                        WHERE LOWER(s.buyer.name) = LOWER(:buyerName)
                          AND LOWER(s.styleCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        ORDER BY s.styleCode ASC
                        """)
        List<String> searchStyles(
                        @Param("buyerName") String buyerName,
                        @Param("keyword") String keyword);

        @Query("""
                        SELECT DISTINCT sc.colorName
                        FROM StyleColor sc
                        WHERE LOWER(sc.style.buyer.name) = LOWER(:buyerName)
                          AND LOWER(sc.style.styleCode) = LOWER(:styleCode)
                          AND LOWER(sc.colorName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                        ORDER BY sc.colorName ASC
                        """)
        List<String> searchColors(
                        @Param("buyerName") String buyerName,
                        @Param("styleCode") String styleCode,
                        @Param("keyword") String keyword);

        @Query("""
                        SELECT DISTINCT i
                        FROM Inspection i
                        LEFT JOIN FETCH i.line
                        LEFT JOIN FETCH i.styleColor sc
                        LEFT JOIN FETCH sc.style s
                        LEFT JOIN FETCH s.buyer
                        LEFT JOIN FETCH i.inspectionDefects d
                        LEFT JOIN FETCH d.defectType dt
                        LEFT JOIN FETCH dt.defectArea
                        WHERE i.createdAt >= :start
                          AND i.createdAt < :end
                        """)
        List<Inspection> findReportInspectionsWithDetails(
                        @Param("start") Instant start,
                        @Param("end") Instant end);

        @Query("""
                        SELECT DISTINCT i
                        FROM Inspection i
                        JOIN FETCH i.line
                        JOIN FETCH i.styleColor sc
                        JOIN FETCH sc.style s
                        JOIN FETCH s.buyer
                        LEFT JOIN FETCH i.inspectionDefects d
                        LEFT JOIN FETCH d.defectType
                        WHERE i.id IN :ids
                        """)
        List<Inspection> findAllWithDetailsByIdIn(
                        @Param("ids") List<String> ids);

        @Query("""
                        SELECT DISTINCT i
                        FROM Inspection i
                        JOIN FETCH i.line
                        JOIN FETCH i.styleColor sc
                        JOIN FETCH sc.style s
                        JOIN FETCH s.buyer
                        LEFT JOIN FETCH i.inspectionDefects d
                        LEFT JOIN FETCH d.defectType dt
                        LEFT JOIN FETCH dt.defectArea
                        LEFT JOIN FETCH i.submittedBy
                        WHERE i.id = :id
                        """)
        Optional<Inspection> findByIdWithDetails(@Param("id") String id);

        @Query(value = """
                        SELECT i.id
                        FROM Inspection i
                        LEFT JOIN i.line l
                        LEFT JOIN i.styleColor sc
                        LEFT JOIN sc.style s
                        LEFT JOIN s.buyer b
                        WHERE (:section IS NULL OR l.section = :section)
                          AND (CAST(:lineId AS string) IS NULL OR l.id = :lineId)
                          AND (
                              CAST(:buyer AS string) IS NULL
                              OR LOWER(b.name) LIKE CONCAT('%', LOWER(CAST(:buyer AS string)), '%')
                          )
                          AND (
                              CAST(:style AS string) IS NULL
                              OR LOWER(s.styleCode) LIKE CONCAT('%', LOWER(CAST(:style AS string)), '%')
                          )
                          AND (
                              CAST(:color AS string) IS NULL
                              OR LOWER(sc.colorName) LIKE CONCAT('%', LOWER(CAST(:color AS string)), '%')
                          )
                        """, countQuery = """
                        SELECT COUNT(i.id)
                        FROM Inspection i
                        LEFT JOIN i.line l
                        LEFT JOIN i.styleColor sc
                        LEFT JOIN sc.style s
                        LEFT JOIN s.buyer b
                        WHERE (:section IS NULL OR l.section = :section)
                          AND (CAST(:lineId AS string) IS NULL OR l.id = :lineId)
                          AND (
                              CAST(:buyer AS string) IS NULL
                              OR LOWER(b.name) LIKE CONCAT('%', LOWER(CAST(:buyer AS string)), '%')
                          )
                          AND (
                              CAST(:style AS string) IS NULL
                              OR LOWER(s.styleCode) LIKE CONCAT('%', LOWER(CAST(:style AS string)), '%')
                          )
                          AND (
                              CAST(:color AS string) IS NULL
                              OR LOWER(sc.colorName) LIKE CONCAT('%', LOWER(CAST(:color AS string)), '%')
                          )
                        """)
        Page<String> findFilteredInspectionIds(
                        @Param("section") Section section,
                        @Param("lineId") String lineId,
                        @Param("buyer") String buyer,
                        @Param("style") String style,
                        @Param("color") String color,
                        Pageable pageable);

        @Query(value = """
                        SELECT i.id
                        FROM Inspection i
                        LEFT JOIN i.line l
                        LEFT JOIN i.styleColor sc
                        LEFT JOIN sc.style s
                        LEFT JOIN s.buyer b
                        WHERE i.submittedBy.id = :userId
                          AND (:section IS NULL OR l.section = :section)
                          AND (:lineId IS NULL OR l.id = :lineId)
                          AND (:buyer IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :buyer, '%')))
                          AND (:style IS NULL OR LOWER(s.styleCode) LIKE LOWER(CONCAT('%', :style, '%')))
                          AND (:color IS NULL OR LOWER(sc.colorName) LIKE LOWER(CONCAT('%', :color, '%')))
                        """, countQuery = """
                        SELECT COUNT(i.id)
                        FROM Inspection i
                        LEFT JOIN i.line l
                        LEFT JOIN i.styleColor sc
                        LEFT JOIN sc.style s
                        LEFT JOIN s.buyer b
                        WHERE i.submittedBy.id = :userId
                          AND (:section IS NULL OR l.section = :section)
                          AND (:lineId IS NULL OR l.id = :lineId)
                          AND (:buyer IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :buyer, '%')))
                          AND (:style IS NULL OR LOWER(s.styleCode) LIKE LOWER(CONCAT('%', :style, '%')))
                          AND (:color IS NULL OR LOWER(sc.colorName) LIKE LOWER(CONCAT('%', :color, '%')))
                        """)
        Page<String> findIdsBySubmittedBy_IdAndFilters(
                        @Param("userId") String userId,
                        @Param("section") Section section,
                        @Param("lineId") String lineId,
                        @Param("buyer") String buyer,
                        @Param("style") String style,
                        @Param("color") String color,
                        Pageable pageable);

        @Query("""
                        SELECT new com.garmentqc.system.dto.InspectionListResponse(
                            i.id,
                            b.name,
                            s.styleCode,
                            sc.colorName,
                            l.name,
                            l.section,
                            COALESCE(i.inspectQuantity, 0),
                            COALESCE(SUM(d.quantity), 0),
                            CASE
                                WHEN COALESCE(i.inspectQuantity, 0) = 0 THEN 0.0
                                ELSE (COALESCE(SUM(d.quantity), 0) * 100.0)
                                     / i.inspectQuantity
                            END,
                            COALESCE(i.inspectQuantity, 0) - COALESCE(SUM(d.quantity), 0),
                            i.qtyCheckCartonToday,
                            i.transferQuantity,
                            i.comment,
                            i.inspectionTimeSlot,
                            i.handfeel,
                            i.grade,
                            i.process,
                            i.washingType,
                            u.id,
                            u.nama,
                            i.createdAt,
                            i.updatedAt
                        )
                        FROM Inspection i
                        JOIN i.line l
                        JOIN i.styleColor sc
                        JOIN sc.style s
                        JOIN s.buyer b
                        LEFT JOIN i.inspectionDefects d
                        LEFT JOIN i.submittedBy u
                        WHERE i.id IN :ids
                        GROUP BY
                            i.id, b.name, s.styleCode, sc.colorName,
                            l.name, l.section, i.inspectQuantity,
                            i.qtyCheckCartonToday, i.transferQuantity,
                            i.comment, i.inspectionTimeSlot, i.handfeel,
                            i.grade, i.process, i.washingType,
                            u.id, u.nama, i.createdAt, i.updatedAt
                        """)
        List<InspectionListResponse> findAllListByIdIn(
                        @Param("ids") List<String> ids);

        @Query("""
                        SELECT
                            i.line.id AS lineId,
                            i.line.name AS lineName,
                            FUNCTION(
                                'date_part',
                                'hour',
                                FUNCTION('timezone', 'Asia/Jakarta', i.createdAt)
                            ) AS hour,
                            COUNT(i.id) AS totalInspections,
                            COALESCE(SUM(i.inspectQuantity), 0) AS actualQuantity
                        FROM Inspection i
                        WHERE i.createdAt >= :start
                          AND i.createdAt < :end
                          AND i.line.section = :section
                        GROUP BY
                            i.line.id,
                            i.line.name,
                            FUNCTION(
                                'date_part',
                                'hour',
                                FUNCTION('timezone', 'Asia/Jakarta', i.createdAt)
                            )
                        ORDER BY i.line.name ASC
                        """)
        List<HourlyLineAggregateProjection> findHourlyTotalsByLine(
                        @Param("start") Instant start,
                        @Param("end") Instant end,
                        @Param("section") Section section);

        @Query("""
                        SELECT
                            FUNCTION(
                                'date_part',
                                'hour',
                                FUNCTION('timezone', 'Asia/Jakarta', i.createdAt)
                            ) AS hour,
                            COUNT(i.id) AS totalInspections,
                            COALESCE(SUM(i.inspectQuantity), 0) AS actualQuantity
                        FROM Inspection i
                        WHERE i.createdAt >= :start
                          AND i.createdAt < :end
                          AND i.line.section = :section
                        GROUP BY
                            FUNCTION(
                                'date_part',
                                'hour',
                                FUNCTION('timezone', 'Asia/Jakarta', i.createdAt)
                            )
                        ORDER BY hour ASC
                        """)
        List<HourlyAggregateProjection> findHourlyOverallTotals(
                        @Param("start") Instant start,
                        @Param("end") Instant end,
                        @Param("section") Section section);
}
