package com.bcs.monitoring.dto;

import com.bcs.monitoring.model.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDeviceRequest(
        @NotBlank String deviceName,
        @NotNull DeviceType deviceType,
        @NotBlank String host,
        @NotBlank String location
) {
}
