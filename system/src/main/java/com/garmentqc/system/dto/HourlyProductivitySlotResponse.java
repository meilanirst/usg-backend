package com.garmentqc.system.dto;

public record HourlyProductivitySlotResponse(
                Integer hour,

                String timeSlot,

                Long totalInspections,

                Long actualQuantity) {
}