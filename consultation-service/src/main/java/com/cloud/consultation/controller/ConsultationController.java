package com.cloud.consultation.controller;

import com.cloud.common.api.ApiResponse;
import com.cloud.consultation.domain.HospitalInfo;
import com.cloud.consultation.domain.SystemConfig;
import com.cloud.consultation.service.ConsultationConfigService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ConsultationController {
    private final ConsultationConfigService consultationConfigService;

    public ConsultationController(ConsultationConfigService consultationConfigService) {
        this.consultationConfigService = consultationConfigService;
    }

    @GetMapping("/hospital")
    public ApiResponse<HospitalInfo> getHospitalInfo() {
        return consultationConfigService.getHospitalInfo();
    }

    @PutMapping("/hospital")
    public ApiResponse<HospitalInfo> saveHospitalInfo(@Valid @RequestBody HospitalInfo hospitalInfo) {
        return consultationConfigService.saveHospitalInfo(hospitalInfo);
    }

    @GetMapping("/configs")
    public ApiResponse<List<SystemConfig>> listConfigs() {
        return consultationConfigService.listConfigs();
    }

    @PutMapping("/configs/{key}")
    public ApiResponse<SystemConfig> upsertConfig(@PathVariable String key, @RequestBody SystemConfig input) {
        return consultationConfigService.upsertConfig(key, input);
    }
}
