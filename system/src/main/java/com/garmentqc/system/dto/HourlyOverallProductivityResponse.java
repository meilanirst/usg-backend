package com.garmentqc.system.dto;

import java.time.LocalDate;
import java.util.List;

import com.garmentqc.system.enums.Section;

public record HourlyOverallProductivityResponse(
                LocalDate date,

                Section section,

                Long totalInspections,

                Long totalActualQuantity,

                List<HourlyProductivitySlotResponse> hourlyData) {
}