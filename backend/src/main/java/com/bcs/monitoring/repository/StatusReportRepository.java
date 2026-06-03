package com.bcs.monitoring.repository;

import com.bcs.monitoring.model.StatusReport;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusReportRepository extends JpaRepository<StatusReport, Long> {

    Optional<StatusReport> findTopByDeviceIdOrderByReportedAtDesc(UUID deviceId);

    List<StatusReport> findByDeviceIdOrderByReportedAtDesc(UUID deviceId, Pageable pageable);
}
