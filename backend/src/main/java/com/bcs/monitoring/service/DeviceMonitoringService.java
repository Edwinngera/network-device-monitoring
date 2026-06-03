package com.bcs.monitoring.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.bcs.monitoring.dto.CreateDeviceRequest;
import com.bcs.monitoring.dto.DeviceDetailResponse;
import com.bcs.monitoring.dto.DeviceSummaryResponse;
import com.bcs.monitoring.dto.StatusReportResponse;
import com.bcs.monitoring.dto.SubmitStatusReportRequest;
import com.bcs.monitoring.dto.UpdateDeviceRequest;
import com.bcs.monitoring.model.Device;
import com.bcs.monitoring.model.DeviceStatus;
import com.bcs.monitoring.model.StatusReport;
import com.bcs.monitoring.repository.DeviceRepository;
import com.bcs.monitoring.repository.StatusReportRepository;

@Service
public class DeviceMonitoringService {

    private static final Duration STALE_WINDOW = Duration.ofMinutes(15);

    private final DeviceRepository deviceRepository;
    private final StatusReportRepository statusReportRepository;
    private final Clock clock;

    public DeviceMonitoringService(
            DeviceRepository deviceRepository,
            StatusReportRepository statusReportRepository,
            Clock clock
    ) {
        this.deviceRepository = deviceRepository;
        this.statusReportRepository = statusReportRepository;
        this.clock = clock;
    }

    @Transactional
    public DeviceSummaryResponse registerDevice(CreateDeviceRequest request) {
        Device device = new Device();
        device.setId(UUID.randomUUID());
        device.setDeviceName(request.deviceName());
        device.setDeviceType(request.deviceType());
        device.setHost(request.host());
        device.setLocation(request.location());
        device.setRegisteredAt(Instant.now(clock));

        Device saved = deviceRepository.save(device);
        return new DeviceSummaryResponse(
                saved.getId(),
                saved.getDeviceName(),
                saved.getDeviceType(),
                saved.getHost(),
                saved.getLocation(),
                saved.getRegisteredAt(),
                null,
                null,
                true
        );
    }

    @Transactional
    public DeviceSummaryResponse updateDevice(UUID deviceId, UpdateDeviceRequest request) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Device not found"));

        device.setDeviceName(request.deviceName());
        device.setDeviceType(request.deviceType());
        device.setHost(request.host());
        device.setLocation(request.location());

        Device saved = deviceRepository.save(device);
        StatusReport latest = statusReportRepository.findTopByDeviceIdOrderByReportedAtDesc(saved.getId()).orElse(null);
        return new DeviceSummaryResponse(
                saved.getId(),
                saved.getDeviceName(),
                saved.getDeviceType(),
                saved.getHost(),
                saved.getLocation(),
                saved.getRegisteredAt(),
                latest != null ? latest.getStatus() : null,
                latest != null ? latest.getReportedAt() : null,
                isStale(latest != null ? latest.getReportedAt() : null)
        );
    }

    @Transactional
    public StatusReportResponse submitStatusReport(UUID deviceId, SubmitStatusReportRequest request) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Device not found"));

        StatusReport report = new StatusReport();
        report.setDevice(device);
        report.setStatus(request.status());
        report.setMessage(request.message());
        report.setReportedAt(request.timestamp() != null ? request.timestamp() : Instant.now(clock));

        StatusReport saved = statusReportRepository.save(report);
        return new StatusReportResponse(saved.getReportedAt(), saved.getStatus(), saved.getMessage());
    }

    @Transactional(readOnly = true)
    public List<DeviceSummaryResponse> listDevices() {
        return deviceRepository.findAll().stream()
                .map(device -> {
                    StatusReport latest = statusReportRepository.findTopByDeviceIdOrderByReportedAtDesc(device.getId())
                            .orElse(null);
                    DeviceStatus currentStatus = latest != null ? latest.getStatus() : null;
                    Instant lastReportAt = latest != null ? latest.getReportedAt() : null;
                    return new DeviceSummaryResponse(
                            device.getId(),
                            device.getDeviceName(),
                            device.getDeviceType(),
                            device.getHost(),
                            device.getLocation(),
                            device.getRegisteredAt(),
                            currentStatus,
                            lastReportAt,
                            isStale(lastReportAt)
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public DeviceDetailResponse getDevice(UUID deviceId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Device not found"));

        StatusReport latest = statusReportRepository.findTopByDeviceIdOrderByReportedAtDesc(deviceId).orElse(null);
        Instant lastReportAt = latest != null ? latest.getReportedAt() : null;
        DeviceStatus currentStatus = latest != null ? latest.getStatus() : null;

        List<StatusReportResponse> reports = statusReportRepository
                .findByDeviceIdOrderByReportedAtDesc(deviceId, PageRequest.of(0, 20))
                .stream()
                .map(report -> new StatusReportResponse(report.getReportedAt(), report.getStatus(), report.getMessage()))
                .toList();

        return new DeviceDetailResponse(
                device.getId(),
                device.getDeviceName(),
                device.getDeviceType(),
                device.getHost(),
                device.getLocation(),
                device.getRegisteredAt(),
                currentStatus,
                lastReportAt,
                isStale(lastReportAt),
                reports
        );
    }

    boolean isStale(Instant lastReportAt) {
        if (lastReportAt == null) {
            return true;
        }
        Instant threshold = Instant.now(clock).minus(STALE_WINDOW);
        return lastReportAt.isBefore(threshold);
    }
}
