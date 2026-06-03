package com.bcs.monitoring.dto;

import com.bcs.monitoring.model.DeviceStatus;
import java.time.Instant;

public record StatusReportResponse(
        Instant timestamp,
        DeviceStatus status,
        String message
) {
}
