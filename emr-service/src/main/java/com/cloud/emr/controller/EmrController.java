package com.cloud.emr.controller;

import com.cloud.common.api.ApiResponse;
import com.cloud.emr.domain.InspectionReport;
import com.cloud.emr.domain.Prescription;
import com.cloud.emr.service.EmrQueryService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EmrController {
    private final EmrQueryService emrQueryService;

    public EmrController(EmrQueryService emrQueryService) {
        this.emrQueryService = emrQueryService;
    }

    @GetMapping("/prescriptions")
    public ApiResponse<List<Prescription>> listPrescriptions(@RequestParam Long patientId) {
        return emrQueryService.listPrescriptions(patientId);
    }

    @GetMapping("/prescriptions/{id}")
    public ApiResponse<Map<String, Object>> getPrescription(@PathVariable Long id) {
        return emrQueryService.getPrescriptionDetail(id);
    }

    @GetMapping("/reports")
    public ApiResponse<List<InspectionReport>> listReports(@RequestParam Long patientId) {
        return emrQueryService.listReports(patientId);
    }

    @GetMapping("/reports/{id}")
    public ApiResponse<InspectionReport> getReport(@PathVariable Long id) {
        return emrQueryService.getReport(id);
    }
}
