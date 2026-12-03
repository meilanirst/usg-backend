package com.garmentqc.system.dto;

import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InlineProductionStatusRequest {

    @PositiveOrZero
    private Integer cutting;

    @PositiveOrZero
    private Integer loading;

    @PositiveOrZero
    private Integer sewing;

    @PositiveOrZero
    private Integer transfer;

    @PositiveOrZero
    private Integer polybag;
}