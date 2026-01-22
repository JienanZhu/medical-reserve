package com.cloud.emr.service;

import com.cloud.common.api.ApiResponse;
import com.cloud.emr.domain.InspectionReport;
import com.cloud.emr.domain.Prescription;
import com.cloud.emr.domain.PrescriptionItem;
import com.cloud.emr.repository.InspectionReportRepository;
import com.cloud.emr.repository.PrescriptionItemRepository;
import com.cloud.emr.repository.PrescriptionRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class EmrQueryService {
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final InspectionReportRepository inspectionReportRepository;

    public EmrQueryService(PrescriptionRepository prescriptionRepository,
                           PrescriptionItemRepository prescriptionItemRepository,
                           InspectionReportRepository inspectionReportRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionItemRepository = prescriptionItemRepository;
        this.inspectionReportRepository = inspectionReportRepository;
    }

    public ApiResponse<List<Prescription>> listPrescriptions(Long patientId) {
        return ApiResponse.ok(prescriptionRepository.findByPatientId(patientId));
    }

    public ApiResponse<Map<String, Object>> getPrescriptionDetail(Long id) {
        Map<String, Object> data = new HashMap<>();
        prescriptionRepository.findById(id).ifPresent(prescription -> data.put("prescription", prescription));
        List<PrescriptionItem> items = prescriptionItemRepository.findByPrescriptionId(id);
        data.put("items", items);
        return ApiResponse.ok(data);
    }

    public ApiResponse<List<InspectionReport>> listReports(Long patientId) {
        return ApiResponse.ok(inspectionReportRepository.findByPatientId(patientId));
    }

    public ApiResponse<InspectionReport> getReport(Long id) {
        return ApiResponse.ok(inspectionReportRepository.findById(id).orElse(null));
    }
}
