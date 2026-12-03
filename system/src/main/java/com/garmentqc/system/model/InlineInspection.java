
package com.garmentqc.system.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.BatchSize;

import com.garmentqc.system.enums.InlineInspectionPurpose;
import com.garmentqc.system.enums.InlineInspectionResult;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inline_inspections")
@Getter
@Setter
@NoArgsConstructor
public class InlineInspection extends BaseEntity {

    @Column(name = "inspection_date", nullable = false)
    private LocalDate inspectionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private InlineInspectionPurpose purpose;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "line_id", nullable = false)
    private Line line;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private Buyer buyer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "style_id", nullable = false)
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "style_color_id", nullable = false)
    private StyleColor styleColor;

    @Column(name = "special_process", length = 255)
    private String specialProcess;

    @Column(name = "qty_order", nullable = false)
    private Integer qtyOrder;

    @Column(name = "total_qty_inspect")
    private Integer totalQtyInspect;

    @Column(name = "content_fabric", length = 255)
    private String contentFabric;

    @OneToMany(mappedBy = "inlineInspection", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<InlineAccessory> accessories = new ArrayList<>();

    @OneToMany(mappedBy = "inlineInspection", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<InlineWorkmanshipComment> workmanshipComments = new ArrayList<>();

    @OneToOne(mappedBy = "inlineInspection", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private InlineProductionStatus productionStatus;

    @Column(name = "additional_comment", columnDefinition = "TEXT")
    private String additionalComment;

    @Enumerated(EnumType.STRING)
    @Column(name = "inspection_result", length = 30)
    private InlineInspectionResult inspectionResult;

    @Column(name = "inspector", nullable = false, length = 150)
    private String inspector;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

}
