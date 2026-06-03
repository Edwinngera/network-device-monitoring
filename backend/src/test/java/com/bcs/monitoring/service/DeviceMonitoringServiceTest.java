package com.bcs.monitoring.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.bcs.monitoring.dto.CreateDeviceRequest;
import com.bcs.monitoring.dto.DeviceDetailResponse;
import com.bcs.monitoring.dto.DeviceSummaryResponse;
import com.bcs.monitoring.model.Device;
import com.bcs.monitoring.model.DeviceStatus;
import com.bcs.monitoring.model.DeviceType;
import com.bcs.monitoring.model.StatusReport;
import com.bcs.monitoring.repository.DeviceRepository;
import com.bcs.monitoring.repository.StatusReportRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeviceMonitoringServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private StatusReportRepository statusReportRepository;

    private DeviceMonitoringService service;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-06-03T10:00:00Z"), ZoneOffset.UTC);
        service = new DeviceMonitoringService(deviceRepository, statusReportRepository, fixedClock);
    }

    @Test
    void registerDeviceDefaultsToStaleWhenNoReports() {
        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DeviceSummaryResponse result = service.registerDevice(
                new CreateDeviceRequest("Edge Router", DeviceType.ROUTER, "10.0.0.1", "HQ")
        );

        assertThat(result.stale()).isTrue();
        assertThat(result.currentStatus()).isNull();
    }

    @Test
    void listDevicesMarksDeviceAsStaleWhenOlderThan15Minutes() {
        UUID id = UUID.randomUUID();
        Device device = buildDevice(id);
        StatusReport oldReport = new StatusReport();
        oldReport.setStatus(DeviceStatus.ONLINE);
        oldReport.setReportedAt(Instant.parse("2026-06-03T09:40:00Z"));

        when(deviceRepository.findAll()).thenReturn(List.of(device));
        when(statusReportRepository.findTopByDeviceIdOrderByReportedAtDesc(id)).thenReturn(Optional.of(oldReport));

        List<DeviceSummaryResponse> result = service.listDevices();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).stale()).isTrue();
    }

    @Test
    void getDeviceReturnsAtMostTwentyReports() {
        UUID id = UUID.randomUUID();
        Device device = buildDevice(id);

        StatusReport latest = new StatusReport();
        latest.setStatus(DeviceStatus.DEGRADED);
        latest.setReportedAt(Instant.parse("2026-06-03T09:59:00Z"));

        List<StatusReport> reports = java.util.stream.IntStream.range(0, 20)
                .mapToObj(i -> {
                    StatusReport report = new StatusReport();
                    report.setStatus(DeviceStatus.ONLINE);
                    report.setReportedAt(Instant.parse("2026-06-03T09:5" + (i % 10) + ":00Z"));
                    report.setMessage("r" + i);
                    return report;
                }).toList();

        when(deviceRepository.findById(id)).thenReturn(Optional.of(device));
        when(statusReportRepository.findTopByDeviceIdOrderByReportedAtDesc(id)).thenReturn(Optional.of(latest));
        when(statusReportRepository.findByDeviceIdOrderByReportedAtDesc(any(), any())).thenReturn(reports);

        DeviceDetailResponse result = service.getDevice(id);

        assertThat(result.recentReports()).hasSize(20);
        assertThat(result.currentStatus()).isEqualTo(DeviceStatus.DEGRADED);
        assertThat(result.stale()).isFalse();
    }

    private Device buildDevice(UUID id) {
        Device device = new Device();
        device.setId(id);
        device.setDeviceName("Core Switch");
        device.setDeviceType(DeviceType.SWITCH);
        device.setHost("10.0.0.2");
        device.setLocation("Site-A");
        device.setRegisteredAt(Instant.parse("2026-06-03T08:00:00Z"));
        return device;
    }
}
