package com.bcs.monitoring.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bcs.monitoring.dto.CreateDeviceRequest;
import com.bcs.monitoring.dto.DeviceDetailResponse;
import com.bcs.monitoring.dto.DeviceSummaryResponse;
import com.bcs.monitoring.dto.StatusReportResponse;
import com.bcs.monitoring.dto.SubmitStatusReportRequest;
import com.bcs.monitoring.dto.UpdateDeviceRequest;
import com.bcs.monitoring.service.DeviceMonitoringService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/devices")
@CrossOrigin(origins = "${FRONTEND_ORIGIN:http://localhost:3000}")
public class DeviceController {

    private final DeviceMonitoringService deviceMonitoringService;

    public DeviceController(DeviceMonitoringService deviceMonitoringService) {
        this.deviceMonitoringService = deviceMonitoringService;
    }

    @PostMapping
    public DeviceSummaryResponse registerDevice(@Valid @RequestBody CreateDeviceRequest request) {
        return deviceMonitoringService.registerDevice(request);
    }

    @PatchMapping("/{deviceId}")
    public DeviceSummaryResponse updateDevice(
            @PathVariable UUID deviceId,
            @Valid @RequestBody UpdateDeviceRequest request
    ) {
        return deviceMonitoringService.updateDevice(deviceId, request);
    }

    @PostMapping("/{deviceId}/status-reports")
    public StatusReportResponse submitStatusReport(
            @PathVariable UUID deviceId,
            @Valid @RequestBody SubmitStatusReportRequest request
    ) {
        return deviceMonitoringService.submitStatusReport(deviceId, request);
    }

    @GetMapping
    public List<DeviceSummaryResponse> listDevices() {
        return deviceMonitoringService.listDevices();
    }

    @GetMapping("/{deviceId}")
    public DeviceDetailResponse getDevice(@PathVariable UUID deviceId) {
        return deviceMonitoringService.getDevice(deviceId);
    }
}
