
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
        List<FinalInspectionPurpose> findPurposesByPoNumber(
                        @Param("poNumber") String poNumber);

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
        List<FinalInspectionStyle> findByInspectionIdWithStyle(
                        @Param("inspectionId") String inspectionId);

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
        List<FinalInspectionStyle> findStylesWithColorsByInspectionId(
                        @Param("id") String id);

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
}
