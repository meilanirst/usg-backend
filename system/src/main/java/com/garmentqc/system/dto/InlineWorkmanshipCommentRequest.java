package com.garmentqc.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InlineWorkmanshipCommentRequest {

    @NotBlank
    private String defectTypeId;

    @NotNull
    @Positive
    private Integer quantity;
}