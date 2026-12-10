package com.example.monitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class DowntimePeriod {
    private LocalDateTime from;
    private LocalDateTime to;
    private String reason;
}
