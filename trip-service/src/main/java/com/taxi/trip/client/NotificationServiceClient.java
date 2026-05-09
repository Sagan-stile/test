package com.taxi.trip.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
public class NotificationServiceClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public NotificationServiceClient(
            RestTemplate restTemplate,
            @Value("${services.notification-service-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public void sendNotification(Long tripId, String recipientType, Long recipientId, String message) {
        try {
            Map<String, Object> request = Map.of(
                    "tripId", tripId,
                    "recipientType", recipientType,
                    "recipientId", recipientId,
                    "message", message
            );
            restTemplate.postForObject(baseUrl + "/notifications", request, Void.class);
            log.info("Уведомление отправлено: trip={}, recipient={}:{}", tripId, recipientType, recipientId);
        } catch (Exception e) {
            log.error("Ошибка при отправке уведомления: {}", e.getMessage());
        }
    }
}
