package com.cloud.consultation.repository;

import com.cloud.consultation.domain.HospitalInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalInfoRepository extends JpaRepository<HospitalInfo, Long> {
}
