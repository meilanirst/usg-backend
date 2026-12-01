
package com.garmentqc.system.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "aql_lot_size_codes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_aql_lot_size_range_level", columnNames = { "min_lot_size", "max_lot_size",
                "inspection_level"
        })
})
@Getter
@Setter
@NoArgsConstructor
public class AqlLotSizeCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "min_lot_size", nullable = false)
    private Integer minLotSize;

    @Column(name = "max_lot_size")
    private Integer maxLotSize;

    @Column(name = "inspection_level", nullable = false)
    private String inspectionLevel = "II";

    @Column(name = "code_letter", nullable = false, length = 2)
    private String codeLetter;

    @Column(name = "sample_size", nullable = false)
    private Integer sampleSize;

    @Column(name = "sample_size_code_letter", nullable = false)
    private String sampleSizeCodeLetter;
}
