package com.example.monitoring.controller;

import com.example.monitoring.dto.DowntimePeriod;
import com.example.monitoring.dto.UptimeResponse;
import com.example.monitoring.entity.AppEntity;
import com.example.monitoring.entity.HealthCheckEntity;
import com.example.monitoring.repository.AppRepository;
import com.example.monitoring.repository.HealthCheckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final AppRepository appRepository;
    private final HealthCheckRepository healthCheckRepository;

    @GetMapping("/uptime")
    public ResponseEntity<UptimeResponse> getUptime(
            @RequestParam Long appId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        AppEntity app = appRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("App not found"));

        List<HealthCheckEntity> checks = healthCheckRepository
                .findByAppIdAndCheckedAtBetweenOrderByCheckedAtAsc(appId, from, to);

        long total = checks.size();
        long failed = checks.stream().filter(c -> "DOWN".equals(c.getStatus())).count();
        double uptime = total == 0 ? 100.0 : ((double) (total - failed) / total) * 100.0;
        uptime = Math.round(uptime * 100.0) / 100.0;

        return ResponseEntity.ok(new UptimeResponse(appId, app.getName(), from, to, uptime, total, failed));
    }

    @GetMapping("/downtimes")
    public ResponseEntity<List<DowntimePeriod>> getDowntimes(
            @RequestParam Long appId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        List<HealthCheckEntity> checks = healthCheckRepository
                .findByAppIdAndCheckedAtBetweenOrderByCheckedAtAsc(appId, from, to);

        List<DowntimePeriod> downtimes = new ArrayList<>();
        LocalDateTime downStart = null;
        String lastReason = null;

        for (HealthCheckEntity check : checks) {
            if ("DOWN".equals(check.getStatus())) {
                if (downStart == null) {
                    downStart = check.getCheckedAt();
                    lastReason = check.getReason();
                }
            } else if ("UP".equals(check.getStatus()) && downStart != null) {
                downtimes.add(new DowntimePeriod(downStart, check.getCheckedAt(), lastReason));
                downStart = null;
                lastReason = null;
            }
        }

        if (downStart != null) {
            downtimes.add(new DowntimePeriod(downStart, to, lastReason));
        }

        return ResponseEntity.ok(downtimes);
    }
}
