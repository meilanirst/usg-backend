package com.garmentqc.system.dto;

import com.garmentqc.system.enums.AccessoryStatus;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InlineAccessoryRequest {

    @NotBlank
    private String accessoryId;

    private AccessoryStatus status;
}