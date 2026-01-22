package com.cloud.appointment.repository;

import com.cloud.appointment.domain.PaymentOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {
    List<PaymentOrder> findByAppointmentId(Long appointmentId);
}
