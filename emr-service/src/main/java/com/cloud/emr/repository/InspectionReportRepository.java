package com.cloud.emr.repository;

import com.cloud.emr.domain.InspectionReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InspectionReportRepository extends JpaRepository<InspectionReport, Long> {
    List<InspectionReport> findByPatientId(Long patientId);
}
