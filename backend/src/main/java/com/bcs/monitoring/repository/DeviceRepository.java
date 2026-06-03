package com.bcs.monitoring.repository;

import com.bcs.monitoring.model.Device;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, UUID> {
}
