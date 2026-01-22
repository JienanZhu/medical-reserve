package com.cloud.consultation.service;

import com.cloud.common.api.ApiResponse;
import com.cloud.common.api.ErrorCode;
import com.cloud.consultation.domain.HospitalInfo;
import com.cloud.consultation.domain.SystemConfig;
import com.cloud.consultation.repository.HospitalInfoRepository;
import com.cloud.consultation.repository.SystemConfigRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultationConfigService {
    private final HospitalInfoRepository hospitalInfoRepository;
    private final SystemConfigRepository systemConfigRepository;

    public ConsultationConfigService(HospitalInfoRepository hospitalInfoRepository,
                                     SystemConfigRepository systemConfigRepository) {
        this.hospitalInfoRepository = hospitalInfoRepository;
        this.systemConfigRepository = systemConfigRepository;
    }

    public ApiResponse<HospitalInfo> getHospitalInfo() {
        List<HospitalInfo> infoList = hospitalInfoRepository.findAll();
        if (infoList.isEmpty()) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "医院信息未配置");
        }
        return ApiResponse.ok(infoList.get(0));
    }

    @Transactional
    public ApiResponse<HospitalInfo> saveHospitalInfo(HospitalInfo input) {
        HospitalInfo info = input;
        if (info.getId() == null && !hospitalInfoRepository.findAll().isEmpty()) {
            info.setId(hospitalInfoRepository.findAll().get(0).getId());
        }
        if (info.getCreatedAt() == null) {
            info.setCreatedAt(LocalDateTime.now());
        }
        info.setUpdatedAt(LocalDateTime.now());
        return ApiResponse.ok(hospitalInfoRepository.save(info));
    }

    public ApiResponse<List<SystemConfig>> listConfigs() {
        return ApiResponse.ok(systemConfigRepository.findAll());
    }

    @Transactional
    public ApiResponse<SystemConfig> upsertConfig(String key, SystemConfig input) {
        Optional<SystemConfig> existing = systemConfigRepository.findByConfigKey(key);
        SystemConfig config = existing.orElseGet(SystemConfig::new);
        config.setConfigKey(key);
        config.setConfigValue(input.getConfigValue());
        config.setDescription(input.getDescription());
        config.setUpdatedAt(LocalDateTime.now());
        return ApiResponse.ok(systemConfigRepository.save(config));
    }
}
