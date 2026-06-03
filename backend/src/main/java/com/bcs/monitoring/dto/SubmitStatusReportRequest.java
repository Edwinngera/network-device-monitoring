package com.bcs.monitoring.dto;

import com.bcs.monitoring.model.DeviceStatus;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record SubmitStatusReportRequest(
        @NotNull DeviceStatus status,
        Instant timestamp,
        String message
) {
}
