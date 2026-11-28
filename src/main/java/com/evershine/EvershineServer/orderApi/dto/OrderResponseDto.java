package com.evershine.EvershineServer.orderApi.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Getter
@Setter @AllArgsConstructor @NoArgsConstructor
public class OrderResponseDto {
    private UUID orderId;
    private String customerName;
    private String phone;
    private List<UUID> productIds;
    private LocalDateTime createdAt;
}