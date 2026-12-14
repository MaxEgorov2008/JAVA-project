package com.example.monitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UptimeResponse {
    private Long appId;
    private String appName;
    private LocalDateTime from;
    private LocalDateTime to;
    private double uptimePercentage;
    private long totalChecks;
    private long failedChecks;
}
