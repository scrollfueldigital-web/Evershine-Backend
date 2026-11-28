package com.evershine.EvershineServer.orderApi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CartItemRequestDto {
    @NotNull(message = "Product ID is required")
    private UUID productId;

    private String productSlug;

    @NotNull(message = "Product name is required")
    private String productName;

    @NotEmpty(message = "Attribute required")
    private List<@NotNull @Valid CartSelectedAttributeDto> selectedAttributes;
    private Integer quantity;
}
