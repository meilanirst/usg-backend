
package com.garmentqc.system.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.garmentqc.system.enums.AccessoryCategory;
import com.garmentqc.system.enums.AccessoryStatus;
import com.garmentqc.system.enums.DefectCategory;
import com.garmentqc.system.enums.InlineInspectionPurpose;
import com.garmentqc.system.enums.InlineInspectionResult;
import com.garmentqc.system.enums.Section;

public record InlineInspectionResponse(

                String id,

                LocalDate inspectionDate,

                InlineInspectionPurpose purpose,

                String lineId,

                String lineName,

                Section lineSection,

                String buyerId,

                String buyerName,

                String styleId,

                String styleCode,

                String styleColorId,

                String colorName,

                String specialProcess,

                Integer qtyOrder,

                Integer totalQtyInspect,

                String contentFabric,

                ProductionStatusResponse productionStatus,

                List<AccessoryResponse> accessories,

                List<WorkmanshipCommentResponse> workmanshipComments,

                String additionalComment,

                InlineInspectionResult inspectionResult,

                String inspector,

                Instant createdAt,

                Instant updatedAt) {

        public record ProductionStatusResponse(

                        Integer cutting,

                        Integer loading,

                        Integer sewing,

                        Integer transfer,

                        Integer polybag) {
        }

        public record AccessoryResponse(

                        String accessoryId,

                        String accessoryName,

                        AccessoryCategory category,

                        AccessoryStatus status) {
        }

        public record WorkmanshipCommentResponse(

                        String defectTypeId,

                        String defectName,

                        String defectAreaId,

                        String defectAreaName,

                        DefectCategory category,

                        Integer quantity) {
        }
}
