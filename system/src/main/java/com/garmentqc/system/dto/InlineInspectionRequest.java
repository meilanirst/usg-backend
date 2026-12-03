package com.garmentqc.system.dto;

import java.time.LocalDate;
import java.util.List;

import com.garmentqc.system.enums.InlineInspectionPurpose;
import com.garmentqc.system.enums.InlineInspectionResult;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InlineInspectionRequest {

    @NotNull
    private LocalDate inspectionDate;

    @NotNull
    private InlineInspectionPurpose purpose;

    @NotNull
    private String lineId;

    @NotNull
    private String buyerId;

    @NotNull
    private String styleId;

    @NotNull
    private String styleColorId;

    @Size(max = 255)
    private String specialProcess;

    @NotNull
    @Positive
    private Integer qtyOrder;

    @NotNull
    @Positive
    Integer totalQtyInspect;

    @Size(max = 255)
    private String contentFabric;

    @Valid
    private List<InlineAccessoryRequest> accessories;

    @Valid
    private List<InlineWorkmanshipCommentRequest> workmanshipComments;

    @Valid
    private InlineProductionStatusRequest productionStatus;

    private String additionalComment;

    private InlineInspectionResult inspectionResult;

    @Size(max = 150)
    private String inspector;
}