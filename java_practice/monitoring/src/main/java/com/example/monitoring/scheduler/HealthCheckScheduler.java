package com.example.monitoring.scheduler;

import com.example.monitoring.entity.AppEntity;
import com.example.monitoring.entity.HealthCheckEntity;
import com.example.monitoring.repository.AppRepository;
import com.example.monitoring.repository.HealthCheckRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class HealthCheckScheduler {

    private final AppRepository appRepository;
    private final HealthCheckRepository healthCheckRepository;
    private final RestTemplate restTemplate;

    @Scheduled(cron = "0/30 * * * * *") // Проверка каждые 30 секунд
    public void checkAllApps() {
        List<AppEntity> apps = appRepository.findByActiveTrue();
        for (AppEntity app : apps) {
            checkSingleApp(app);
        }
    }

    private void checkSingleApp(AppEntity app) {
        HealthCheckEntity check = new HealthCheckEntity();
        check.setApp(app);
        check.setCheckedAt(LocalDateTime.now());

        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(app.getUrl(), Map.class);
            Map<String, Object> body = response.getBody();

            if (body != null && "UP".equalsIgnoreCase(String.valueOf(body.get("status")))) {
                check.setStatus("UP");
                check.setReason("OK");
            } else {
                check.setStatus("DOWN");
                check.setReason("Service returned status: " + (body != null ? body.get("status") : "EMPTY"));
            }
        } catch (HttpStatusCodeException e) {
            check.setStatus("DOWN");
            check.setReason("HTTP Error: " + e.getStatusCode());
        } catch (ResourceAccessException e) {
            check.setStatus("DOWN");
            check.setReason("Connection error / Timeout");
        } catch (Exception e) {
            check.setStatus("DOWN");
            check.setReason("Unexpected error: " + e.getMessage());
        }

        healthCheckRepository.save(check);
        log.info("Checked [{}]: status={}, reason={}", app.getName(), check.getStatus(), check.getReason());
    }
}
