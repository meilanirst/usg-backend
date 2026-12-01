
package com.garmentqc.system.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "aql_levels")
@Getter
@Setter
@NoArgsConstructor
public class AqlLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aql_value", nullable = false, unique = true, precision = 5, scale = 3)
    private BigDecimal aqlValue;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
