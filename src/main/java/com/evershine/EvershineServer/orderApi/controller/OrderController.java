package com.evershine.EvershineServer.orderApi.controller;

import com.evershine.EvershineServer.blogApi.dto.PageResponseDto;
import com.evershine.EvershineServer.orderApi.dto.CartItemRequestDto;
import com.evershine.EvershineServer.orderApi.dto.OrderResponseDto;
import com.evershine.EvershineServer.orderApi.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','DEVELOPER')")
    public ResponseEntity<OrderResponseDto> createOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody List<CartItemRequestDto> items) {
        return ResponseEntity.ok(orderService.createOrder(userDetails.getUsername(), items));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasAnyRole('USER','DEVELOPER')")
    public ResponseEntity<PageResponseDto<OrderResponseDto>> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(orderService.getMyOrders(userDetails.getUsername(), page));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponseDto<OrderResponseDto>> getAllOrders(
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(orderService.getAllOrder(page));
    }

    @DeleteMapping("/admin/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Boolean>> deleteOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.deleteOrder(orderId));
    }
}
