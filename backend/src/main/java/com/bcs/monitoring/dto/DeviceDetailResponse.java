package com.bcs.monitoring.dto;

import com.bcs.monitoring.model.DeviceStatus;
import com.bcs.monitoring.model.DeviceType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DeviceDetailResponse(
        UUID id,
        String deviceName,
        DeviceType deviceType,
        String host,
        String location,
        Instant registeredAt,
        DeviceStatus currentStatus,
        Instant lastReportAt,
        boolean stale,
        List<StatusReportResponse> recentReports
) {
}
