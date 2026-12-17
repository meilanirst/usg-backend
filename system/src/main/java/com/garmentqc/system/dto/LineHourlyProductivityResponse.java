package com.garmentqc.system.dto;

import java.util.List;

public record LineHourlyProductivityResponse(
                String lineId,

                String lineName,

                Long totalInspections,

                Long totalActualQuantity,

                List<HourlyProductivitySlotResponse> hourlyData) {
}