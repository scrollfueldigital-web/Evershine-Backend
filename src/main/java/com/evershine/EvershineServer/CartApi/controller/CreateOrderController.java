package com.evershine.EvershineServer.CartApi.controller;

import com.evershine.EvershineServer.securityConf.dto.CreateOrderRequest;
import com.evershine.EvershineServer.securityConf.service.WhatsAppService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class CreateOrderController {

    private final WhatsAppService whatsAppService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        String enquiryId = UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();

        try {

            String wamid = whatsAppService.sendOrderConfirmation(
                    request.getPhone(),
                    request.getCustomerName(),
                    enquiryId,
                    request.getItems()
            );

            return ResponseEntity.ok(
                    java.util.Map.of(
                            "success", true,
                            "enquiryId", enquiryId,
                            "message", "Enquiry confirmation sent",
                            "whatsappMessageId", wamid
                    )
            );

        } catch (Exception ex) {

            log.error(
                    "Enquiry {} received, but WhatsApp confirmation failed",
                    enquiryId,
                    ex
            );

            return ResponseEntity.ok(
                    java.util.Map.of(
                            "success", true,
                            "enquiryId", enquiryId,
                            "message",
                            "Enquiry received, but WhatsApp confirmation could not be sent"
                    )
            );
        }
    }
}