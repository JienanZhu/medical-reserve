package com.cloud.appointment.service;

import com.cloud.appointment.domain.Appointment;
import com.cloud.appointment.domain.PaymentOrder;
import com.cloud.appointment.dto.AppointmentRequest;
import com.cloud.appointment.dto.AppointmentVO;
import com.cloud.appointment.dto.PaymentRequest;
import com.cloud.appointment.repository.AppointmentRepository;
import com.cloud.appointment.repository.PaymentOrderRepository;
import com.cloud.common.api.ApiResponse;
import com.cloud.common.api.ErrorCode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
public class AppointmentManageService {
    private final AppointmentRepository appointmentRepository;
    private final PaymentOrderRepository paymentOrderRepository;
    private final RestTemplate restTemplate;

    @Value("${doctor.service.url:http://localhost:8082}")
    private String doctorServiceUrl;

    public AppointmentManageService(AppointmentRepository appointmentRepository,
                                    PaymentOrderRepository paymentOrderRepository) {
        this.appointmentRepository = appointmentRepository;
        this.paymentOrderRepository = paymentOrderRepository;
        this.restTemplate = new RestTemplate();
    }

    @Transactional
    public ApiResponse<Appointment> createAppointment(AppointmentRequest request) {
        Appointment appointment = new Appointment();
        appointment.setPatientId(request.getPatientId());
        appointment.setDepartmentId(request.getDepartmentId());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setScheduleId(request.getScheduleId());
        appointment.setVisitDate(request.getVisitDate());
        appointment.setTimeSlot(request.getTimeSlot());
        appointment.setFee(request.getFee());
        appointment.setStatus("CREATED");
        appointment.setCreatedAt(LocalDateTime.now());
        return ApiResponse.ok(appointmentRepository.save(appointment));
    }

    public ApiResponse<List<Appointment>> listAppointments(Long patientId) {
        if (patientId == null) {
            return ApiResponse.ok(appointmentRepository.findAll());
        }
        return ApiResponse.ok(appointmentRepository.findByPatientId(patientId));
    }

    public ApiResponse<List<AppointmentVO>> listAppointmentsWithDetails(Long patientId) {
        List<Appointment> appointments;
        if (patientId == null) {
            appointments = appointmentRepository.findAll();
        } else {
            appointments = appointmentRepository.findByPatientId(patientId);
        }

        // Fetch all doctors and departments once
        java.util.Map<Long, String> doctorNameMap = new java.util.HashMap<>();
        java.util.Map<Long, Long> doctorDeptMap = new java.util.HashMap<>();
        java.util.Map<Long, String> departmentMap = new java.util.HashMap<>();

        try {
            String url = doctorServiceUrl + "/api/doctors";
            ApiResponse response = restTemplate.getForObject(url, ApiResponse.class);
            if (response != null && response.getData() != null) {
                List<Object> doctors = (List<Object>) response.getData();
                for (Object obj : doctors) {
                    if (obj instanceof java.util.LinkedHashMap) {
                        java.util.LinkedHashMap map = (java.util.LinkedHashMap) obj;
                        Long id = ((Number) map.get("id")).longValue();
                        String name = (String) map.get("name");
                        Long deptId = ((Number) map.get("departmentId")).longValue();
                        doctorNameMap.put(id, name);
                        doctorDeptMap.put(id, deptId);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch doctors: " + e.getMessage());
        }

        try {
            String url = doctorServiceUrl + "/api/departments";
            ApiResponse response = restTemplate.getForObject(url, ApiResponse.class);
            if (response != null && response.getData() != null) {
                List<Object> departments = (List<Object>) response.getData();
                for (Object obj : departments) {
                    if (obj instanceof java.util.LinkedHashMap) {
                        java.util.LinkedHashMap map = (java.util.LinkedHashMap) obj;
                        Long id = ((Number) map.get("id")).longValue();
                        String name = (String) map.get("name");
                        departmentMap.put(id, name);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch departments: " + e.getMessage());
        }

        List<AppointmentVO> vos = new ArrayList<>();
        for (Appointment apt : appointments) {
            AppointmentVO vo = new AppointmentVO();
            vo.setId(apt.getId());
            vo.setPatientId(apt.getPatientId());
            vo.setDoctorId(apt.getDoctorId());
            vo.setVisitDate(apt.getVisitDate());
            vo.setTimeSlot(apt.getTimeSlot());
            vo.setStatus(apt.getStatus());
            vo.setFee(apt.getFee());
            vo.setCreatedAt(apt.getCreatedAt());

            // Set doctor name from map
            vo.setDoctorName(doctorNameMap.getOrDefault(apt.getDoctorId(), "医生" + apt.getDoctorId()));

            // Get the actual department from doctor's data, not from appointment
            Long actualDeptId = doctorDeptMap.get(apt.getDoctorId());
            if (actualDeptId != null) {
                vo.setDepartmentId(actualDeptId);
                vo.setDepartmentName(departmentMap.getOrDefault(actualDeptId, "科室" + actualDeptId));
            } else {
                // Fallback to appointment's department_id if doctor not found
                vo.setDepartmentId(apt.getDepartmentId());
                vo.setDepartmentName(departmentMap.getOrDefault(apt.getDepartmentId(), "科室" + apt.getDepartmentId()));
            }

            vos.add(vo);
        }
        return ApiResponse.ok(vos);
    }

    @Transactional
    public ApiResponse<Appointment> updateStatus(Long id, String status) {
        Optional<Appointment> existing = appointmentRepository.findById(id);
        if (existing.isEmpty()) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "预约记录不存在");
        }
        Appointment appointment = existing.get();
        appointment.setStatus(status);
        appointment.setUpdatedAt(LocalDateTime.now());
        return ApiResponse.ok(appointmentRepository.save(appointment));
    }

    @Transactional
    public ApiResponse<PaymentOrder> createPayment(PaymentRequest request) {
        Optional<Appointment> appointmentOptional = appointmentRepository.findById(request.getAppointmentId());
        if (appointmentOptional.isEmpty()) {
            return ApiResponse.fail(ErrorCode.NOT_FOUND.getCode(), "预约不存在");
        }
        
        Appointment appointment = appointmentOptional.get();
        
        // Create payment order
        PaymentOrder order = new PaymentOrder();
        order.setAppointmentId(request.getAppointmentId());
        order.setAmount(request.getAmount());
        order.setPayChannel(request.getPayChannel());
        order.setStatus("SUCCESS");
        order.setCreatedAt(LocalDateTime.now());
        PaymentOrder savedOrder = paymentOrderRepository.save(order);
        
        // Update appointment status to PAID
        appointment.setStatus("PAID");
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentRepository.save(appointment);
        
        return ApiResponse.ok(savedOrder);
    }

    public ApiResponse<List<PaymentOrder>> listPayments(Long appointmentId) {
        return ApiResponse.ok(paymentOrderRepository.findByAppointmentId(appointmentId));
    }
}
