package com.evershine.EvershineServer.securityConf.service;

import com.evershine.EvershineServer.orderApi.dto.CartItemRequestDto;
import com.evershine.EvershineServer.securityConf.config.WhatsAppClient;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WhatsAppService {

    private final WhatsAppClient whatsAppClient;

    @Async
    public void sendOrderConfirmation(
            String phone,
            String customerName,
            String enquiryId,
            List<CartItemRequestDto> items) {

        try {
            String productsMessage = buildProductsMessage(items);

            phone = formatIndianWhatsAppNumber(phone);

            whatsAppClient.sendConfirmation(
                    phone,
                    customerName,
                    enquiryId,
                    productsMessage
            );
        } catch (Exception e) {
            // order should not fail
        }
    }

    private String formatIndianWhatsAppNumber(String rawPhone) {
        if (rawPhone == null || rawPhone.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        // 1. Remove everything except digits (+, spaces, dashes)
        String digits = rawPhone.replaceAll("\\D", "");

        // 2. Extract the 10-digit core
        String tenDigits;
        if (digits.length() == 10) {
            tenDigits = digits;
        } else if (digits.length() == 12 && digits.startsWith("91")) {
            tenDigits = digits.substring(2);
        } else {
            throw new IllegalArgumentException("Invalid Indian phone number format");
        }

        // 3. Verify the leftover 10 digits strictly start with 6, 7, 8, or 9
        if (!tenDigits.matches("^[6-9]\\d{9}$")) {
            throw new IllegalArgumentException("Invalid Indian mobile number");
        }

        // 4. Return exact E.164 format without '+' for Meta WhatsApp API
        return "91" + tenDigits;
    }

    private String buildProductsMessage(
            List<CartItemRequestDto> items) {

        StringBuilder message = new StringBuilder();

        int index = 1;

        for (CartItemRequestDto item : items) {

            message.append(index++)
                    .append(". ")
                    .append(item.getProductName())
                    .append(", ");

            message.append("https://www.evershineprefab.com/products/")
                    .append(item.getProductSlug())
                    .append(", ");

            message.append("Quantity: ")
                    .append(item.getQuantity())
                    .append(", ");

            if (item.getSelectedAttributes() != null) {
                item.getSelectedAttributes().forEach((cartAttr) ->
                message
                        .append(cartAttr.getLabel())
                        .append(": ")
                        .append(cartAttr.getValue())
                        .append(" ")
                        .append(
                                cartAttr.getUnit()!=null?cartAttr.getUnit():"")
                        .append(", ")
                );
}

            message.append(", ");
        }
        String messageStr = message.toString().trim();
        if (messageStr.length() > 950) {
            messageStr = messageStr.substring(0, 932) + "...and more items";
        }
        return messageStr;
    }
}