package com.garmentqc.system.dto;

import java.time.Instant;

import com.garmentqc.system.enums.Section;
import com.garmentqc.system.enums.WashingType;

public record InspectionListResponse(

        String id,

        String buyer,

        String styleCode,

        String colorName,

        String lineName,

        Section section,

        Integer inspectQuantity,

        Long totalDefect,

        Double defectPercentage,

        Long goodQc,

        Integer qtyCheckCartonToday,

        Integer transferQuantity,

        String comment,

        String inspectionTimeSlot,

        String handfeel,

        String grade,

        String process,

        WashingType washingType,

        String submittedById,

        String submittedByName,

        Instant createdAt,

        Instant updatedAt) {
}