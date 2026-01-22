package com.cloud.doctor.service;

import com.cloud.common.api.ApiResponse;
import com.cloud.common.api.ErrorCode;
import com.cloud.doctor.domain.Department;
import com.cloud.doctor.domain.Doctor;
import com.cloud.doctor.domain.DoctorSchedule;
import com.cloud.doctor.dto.DepartmentRequest;
import com.cloud.doctor.dto.DoctorRequest;
import com.cloud.doctor.dto.ScheduleRequest;
import com.cloud.doctor.repository.DepartmentRepository;
import com.cloud.doctor.repository.DoctorRepository;
import com.cloud.doctor.repository.DoctorScheduleRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DoctorCatalogService {
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;

    public DoctorCatalogService(DepartmentRepository departmentRepository,
                                DoctorRepository doctorRepository,
                                DoctorScheduleRepository scheduleRepository) {
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public ApiResponse<List<Department>> listDepartments(String category) {
        if (category == null || category.isBlank()) {
            return ApiResponse.ok(departmentRepository.findAll());
        }
        return ApiResponse.ok(departmentRepository.findByCategory(category));
    }

    @Transactional
    public ApiResponse<Department> createDepartment(DepartmentRequest request) {
        Department department = new Department();
        department.setName(request.getName());
        department.setCategory(request.getCategory());
        department.setDescription(request.getDescription());
        department.setStatus("ACTIVE");
        department.setCreatedAt(LocalDateTime.now());
        return ApiResponse.ok(departmentRepository.save(department));
    }

    public ApiResponse<List<Doctor>> listDoctors(Long departmentId) {
        if (departmentId == null) {
            return ApiResponse.ok(doctorRepository.findAll());
        }
        return ApiResponse.ok(doctorRepository.findByDepartmentId(departmentId));
    }

    @Transactional
    public ApiResponse<Doctor> createDoctor(DoctorRequest request) {
        Doctor doctor = new Doctor();
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setName(request.getName());
        doctor.setTitle(request.getTitle());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setAvatar(request.getAvatar());
        doctor.setStatus("ACTIVE");
        doctor.setCreatedAt(LocalDateTime.now());
        return ApiResponse.ok(doctorRepository.save(doctor));
    }

    public ApiResponse<List<DoctorSchedule>> listSchedules(Long doctorId) {
        return ApiResponse.ok(scheduleRepository.findByDoctorId(doctorId));
    }

    @Transactional
    public ApiResponse<DoctorSchedule> createSchedule(ScheduleRequest request) {
        Optional<Doctor> doctorOptional = doctorRepository.findById(request.getDoctorId());
        if (doctorOptional.isEmpty()) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "医生不存在");
        }
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctorId(request.getDoctorId());
        schedule.setDate(request.getDate());
        schedule.setTimeSlot(request.getTimeSlot());
        schedule.setQuota(request.getQuota());
        schedule.setRemaining(request.getQuota());
        schedule.setCreatedAt(LocalDateTime.now());
        return ApiResponse.ok(scheduleRepository.save(schedule));
    }

    @Transactional
    public ApiResponse<DoctorSchedule> updateSchedule(Long id, ScheduleRequest request) {
        Optional<DoctorSchedule> scheduleOptional = scheduleRepository.findById(id);
        if (scheduleOptional.isEmpty()) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "排班记录不存在");
        }
        DoctorSchedule schedule = scheduleOptional.get();
        schedule.setDate(request.getDate());
        schedule.setTimeSlot(request.getTimeSlot());
        schedule.setQuota(request.getQuota());
        // Keep remaining proportional if quota changed
        if (request.getQuota() != null && !request.getQuota().equals(schedule.getQuota())) {
            int booked = schedule.getQuota() - schedule.getRemaining();
            schedule.setRemaining(Math.max(0, request.getQuota() - booked));
        }
        return ApiResponse.ok(scheduleRepository.save(schedule));
    }

    @Transactional
    public ApiResponse<Void> deleteSchedule(Long id) {
        if (!scheduleRepository.existsById(id)) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "排班记录不存在");
        }
        scheduleRepository.deleteById(id);
        return ApiResponse.ok(null);
    }
}
