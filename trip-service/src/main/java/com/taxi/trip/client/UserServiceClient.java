package com.taxi.trip.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
public class UserServiceClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public UserServiceClient(
            RestTemplate restTemplate,
            @Value("${services.user-service-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public boolean passengerExists(Long passengerId) {
        try {
            Boolean exists = restTemplate.getForObject(
                    baseUrl + "/passengers/{id}/exists", Boolean.class, passengerId);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("Ошибка при проверке пассажира {}: {}", passengerId, e.getMessage());
            throw new RuntimeException("User Service недоступен");
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> assignDriver() {
        try {
            return restTemplate.postForObject(baseUrl + "/drivers/assign", null, Map.class);
        } catch (Exception e) {
            log.error("Ошибка при назначении водителя: {}", e.getMessage());
            throw new RuntimeException("Не удалось назначить водителя: " + e.getMessage());
        }
    }

    public void updateDriverStatus(Long driverId, String status) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(Map.of("status", status), headers);

            restTemplate.exchange(
                    baseUrl + "/drivers/{id}/status",
                    HttpMethod.PATCH,
                    entity,
                    Void.class,
                    driverId);
        } catch (Exception e) {
            log.error("Ошибка при обновлении статуса водителя {}: {}", driverId, e.getMessage());
        }
    }

    public void updateDriverRating(Long driverId, Double rating) {
        try {
            restTemplate.exchange(
                    baseUrl + "/drivers/{id}/rating?rating={rating}",
                    HttpMethod.PATCH,
                    null,
                    Void.class,
                    driverId, rating);
        } catch (Exception e) {
            log.error("Ошибка при обновлении рейтинга водителя {}: {}", driverId, e.getMessage());
        }
    }
}
