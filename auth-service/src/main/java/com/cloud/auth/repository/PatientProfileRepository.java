package com.cloud.auth.repository;

import com.cloud.auth.domain.PatientProfile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long> {
    List<PatientProfile> findByUserId(Long userId);
}
