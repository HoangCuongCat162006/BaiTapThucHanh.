package com.example.baitapthuchanh.domain;

import java.time.LocalDateTime;

public record Appointment(Long id, String patientName, Long doctorId, Long serviceId,
                          LocalDateTime startAt, AppointmentStatus status) {
    public Appointment withStatus(AppointmentStatus newStatus) {
        return new Appointment(id, patientName, doctorId, serviceId, startAt, newStatus);
    }
}
