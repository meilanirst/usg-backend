package com.garmentqc.system.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.garmentqc.system.enums.InlineInspectionPurpose;
import com.garmentqc.system.enums.InlineInspectionResult;
import com.garmentqc.system.enums.Section;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InlineInspectionListResponse {

    private String id;

    private LocalDate inspectionDate;

    private InlineInspectionPurpose purpose;

    private String lineId;

    private String lineName;

    private Section section;

    private String buyerId;

    private String buyerName;

    private String styleId;

    private String styleCode;

    private String styleColorId;

    private String colorName;

    private Integer qtyOrder;

    private Integer totalQtyInspect;

    private InlineInspectionResult inspectionResult;

    private String inspector;

    private Instant createdAt;

    private Instant updatedAt;
}