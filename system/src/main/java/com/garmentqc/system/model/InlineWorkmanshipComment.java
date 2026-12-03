package com.garmentqc.system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inline_workmanship_comments", uniqueConstraints = {
        @UniqueConstraint(name = "uk_inline_inspection_defect_type", columnNames = { "inline_inspection_id",
                "defect_type_id" })
})
@Getter
@Setter
@NoArgsConstructor
public class InlineWorkmanshipComment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inline_inspection_id", nullable = false)
    private InlineInspection inlineInspection;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "defect_type_id", nullable = false)
    private DefectType defectType;

    @Positive
    @Column(nullable = false)
    private Integer quantity;
}