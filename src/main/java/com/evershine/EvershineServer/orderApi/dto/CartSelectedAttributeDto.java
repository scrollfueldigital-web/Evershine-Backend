package com.evershine.EvershineServer.orderApi.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartSelectedAttributeDto {
    @NotNull(message = "Label is needed")
    private String label;
    @NotNull(message = "Unit is needed")
    private String unit;
    private String value;
}
