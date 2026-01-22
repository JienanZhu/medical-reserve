package com.cloud.doctor.controller;

import com.cloud.common.api.ApiResponse;
import com.cloud.doctor.domain.Department;
import com.cloud.doctor.domain.Doctor;
import com.cloud.doctor.domain.DoctorSchedule;
import com.cloud.doctor.dto.DepartmentRequest;
import com.cloud.doctor.dto.DoctorRequest;
import com.cloud.doctor.dto.ScheduleRequest;
import com.cloud.doctor.service.DoctorCatalogService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DoctorController {
    private final DoctorCatalogService doctorCatalogService;

    public DoctorController(DoctorCatalogService doctorCatalogService) {
        this.doctorCatalogService = doctorCatalogService;
    }

    @GetMapping("/departments")
    public ApiResponse<List<Department>> listDepartments(@RequestParam(required = false) String category) {
        return doctorCatalogService.listDepartments(category);
    }

    @PostMapping("/departments")
    public ApiResponse<Department> createDepartment(@Valid @RequestBody DepartmentRequest request) {
        return doctorCatalogService.createDepartment(request);
    }

    @GetMapping("/doctors")
    public ApiResponse<List<Doctor>> listDoctors(@RequestParam(required = false) Long departmentId) {
        return doctorCatalogService.listDoctors(departmentId);
    }

    @PostMapping("/doctors")
    public ApiResponse<Doctor> createDoctor(@Valid @RequestBody DoctorRequest request) {
        return doctorCatalogService.createDoctor(request);
    }

    @GetMapping("/doctors/schedules")
    public ApiResponse<List<DoctorSchedule>> listSchedules(@RequestParam Long doctorId) {
        return doctorCatalogService.listSchedules(doctorId);
    }

    @PostMapping("/doctors/schedules")
    public ApiResponse<DoctorSchedule> createSchedule(@Valid @RequestBody ScheduleRequest request) {
        return doctorCatalogService.createSchedule(request);
    }

    @PutMapping("/doctors/schedules/{id}")
    public ApiResponse<DoctorSchedule> updateSchedule(@PathVariable Long id, @Valid @RequestBody ScheduleRequest request) {
        return doctorCatalogService.updateSchedule(id, request);
    }

    @DeleteMapping("/doctors/schedules/{id}")
    public ApiResponse<Void> deleteSchedule(@PathVariable Long id) {
        return doctorCatalogService.deleteSchedule(id);
    }
}
