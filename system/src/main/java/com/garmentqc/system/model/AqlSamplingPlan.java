
package com.garmentqc.system.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "aql_sampling_plans", uniqueConstraints = {
        @UniqueConstraint(name = "uk_aql_sampling_code_level", columnNames = { "lot_size_code_id", "aql_level_id" })
})
@Getter
@Setter
@NoArgsConstructor
public class AqlSamplingPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lot_size_code_id", nullable = false)
    private AqlLotSizeCode lotSizeCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aql_level_id", nullable = false)
    private AqlLevel aqlLevel;

    @Column(name = "effective_code_letter", length = 2)
    private String effectiveCodeLetter;

    @Column(name = "sample_size", nullable = false)
    private Integer sampleSize;

    @Column(name = "acceptance_number")
    private Integer acceptanceNumber;

    @Column(name = "rejection_number")
    private Integer rejectionNumber;

}
