package com.evershine.EvershineServer.securityConf.config;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class WhatsAppClient {

    private final RestClient whatsAppRestClient;

    @Value("${whatsapp.phone-number-id}")
    private String phoneNumberId;

    @Value("${whatsapp.api-version}")
    private String apiVersion;

    @Value("${whatsapp.template-name}")
    private String templateName;

    @Value("${whatsapp.language}")
    private String language;

    public String sendConfirmation(
            String phone,
            String customerName,
            String enquiryId,
            String productsMessage) {

        Map<String, Object> body = Map.of(
                "messaging_product", "whatsapp",
                "to", phone,
                "type", "template",
                "template", Map.of(
                        "name", templateName,
                        "language", Map.of("code", language),
                        "components", List.of(
                                Map.of(
                                        "type", "body",
                                        "parameters", List.of(
                                                Map.of(
                                                        "type", "text",
                                                        "text", customerName
                                                ),
                                                Map.of(
                                                        "type", "text",
                                                        "text", enquiryId
                                                ),
                                                Map.of(
                                                        "type", "text",
                                                        "text", productsMessage
                                                )
                                        )
                                )
                        )
                )
        );

        JsonNode response = whatsAppRestClient.post()
                .uri("/{version}/{phoneId}/messages",
                        apiVersion, phoneNumberId)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        if (response == null
                || !response.path("messages").isArray()
                || response.path("messages").isEmpty()
                || !response.path("messages").get(0)
                .hasNonNull("id")) {

            throw new IllegalStateException(
                    "Invalid WhatsApp API response"
            );
        }

        return response.path("messages")
                .path(0)
                .path("id")
                .asText();
    }
}