package com.garmentqc.system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inline_production_status")
@Getter
@Setter
@NoArgsConstructor
public class InlineProductionStatus extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inline_inspection_id", nullable = false, unique = true)
    private InlineInspection inlineInspection;

    @PositiveOrZero
    @Column(name = "cutting")
    private Integer cutting;

    @PositiveOrZero
    @Column(name = "loading")
    private Integer loading;

    @PositiveOrZero
    @Column(name = "sewing")
    private Integer sewing;

    @PositiveOrZero
    @Column(name = "transfer")
    private Integer transfer;

    @PositiveOrZero
    @Column(name = "polybag")
    private Integer polybag;
}