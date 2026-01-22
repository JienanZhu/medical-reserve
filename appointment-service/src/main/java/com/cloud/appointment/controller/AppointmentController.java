package com.cloud.appointment.controller;

import com.cloud.appointment.domain.Appointment;
import com.cloud.appointment.domain.PaymentOrder;
import com.cloud.appointment.dto.AppointmentRequest;
import com.cloud.appointment.dto.AppointmentVO;
import com.cloud.appointment.dto.PaymentRequest;
import com.cloud.appointment.service.AppointmentManageService;
import com.cloud.common.api.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentManageService appointmentManageService;

    public AppointmentController(AppointmentManageService appointmentManageService) {
        this.appointmentManageService = appointmentManageService;
    }

    @PostMapping("/appointments")
    public ApiResponse<Appointment> createAppointment(@Valid @RequestBody AppointmentRequest request) {
        return appointmentManageService.createAppointment(request);
    }

    @GetMapping("/appointments")
    public ApiResponse<List<AppointmentVO>> listAppointments(@RequestParam(required = false) Long patientId) {
        return appointmentManageService.listAppointmentsWithDetails(patientId);
    }

    @PutMapping("/appointments/status")
    public ApiResponse<Appointment> updateStatus(@RequestParam Long id, @RequestParam String status) {
        return appointmentManageService.updateStatus(id, status);
    }

    @PostMapping("/payments")
    public ApiResponse<PaymentOrder> createPayment(@Valid @RequestBody PaymentRequest request) {
        return appointmentManageService.createPayment(request);
    }

    @GetMapping("/payments")
    public ApiResponse<List<PaymentOrder>> listPayments(@RequestParam Long appointmentId) {
        return appointmentManageService.listPayments(appointmentId);
    }
}
