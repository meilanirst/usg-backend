package com.garmentqc.system.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SectionProductivityPeriodSummaryResponse {

    private String section;

    private LocalDate startDate;

    private LocalDate endDate;

    private int totalOperators;

    private int completedOperatorDays;

    private long totalInspectedQuantity;

    private long totalTargetQuantity;

    private double productivityRate;

    private long remainingQuantity;
}