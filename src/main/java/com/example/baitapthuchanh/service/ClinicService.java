package com.example.baitapthuchanh.service;

import com.example.baitapthuchanh.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class ClinicService {
    private final List<Doctor> doctors = List.of(
            new Doctor(1L, "Nguyễn Minh Anh", "Nha khoa tổng quát", "08:00-12:00, 13:30-17:30"),
            new Doctor(2L, "Trần Hoàng Nam", "Chỉnh nha", "08:00-12:00, 13:30-17:30"),
            new Doctor(3L, "Lê Thu Hà", "Nha khoa trẻ em", "09:00-12:00, 14:00-18:00"));
    private final List<ServiceItem> services = List.of(
            new ServiceItem(1L, "Khám tổng quát", "Khám và tư vấn sức khỏe răng miệng", BigDecimal.valueOf(200_000)),
            new ServiceItem(2L, "Lấy cao răng", "Vệ sinh và lấy cao răng", BigDecimal.valueOf(350_000)),
            new ServiceItem(3L, "Tư vấn chỉnh nha", "Tư vấn kế hoạch niềng răng", BigDecimal.valueOf(300_000)));
    private final Map<Long, Appointment> appointments = new LinkedHashMap<>();
    private final AtomicLong appointmentIds = new AtomicLong(100);

    public synchronized List<Doctor> findDoctors(String specialty) {
        if (specialty == null || specialty.isBlank()) return doctors;
        String query = specialty.toLowerCase(Locale.ROOT);
        return doctors.stream().filter(d -> d.specialty().toLowerCase(Locale.ROOT).contains(query)
                || d.name().toLowerCase(Locale.ROOT).contains(query)).toList();
    }

    public List<ServiceItem> listServices() { return services; }

    public synchronized List<String> availableSlots(Long doctorId, LocalDate date) {
        if (doctors.stream().noneMatch(d -> d.id().equals(doctorId))) return List.of();
        Set<LocalDateTime> booked = appointments.values().stream()
                .filter(a -> a.doctorId().equals(doctorId) && a.status() == AppointmentStatus.BOOKED)
                .map(Appointment::startAt).collect(Collectors.toSet());
        return List.of(LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0))
                .stream().map(t -> LocalDateTime.of(date, t)).filter(t -> !booked.contains(t))
                .map(LocalDateTime::toString).toList();
    }

    public synchronized Appointment book(String patientName, Long doctorId, Long serviceId, LocalDateTime startAt) {
        if (patientName == null || patientName.isBlank() || doctorId == null || serviceId == null || startAt == null)
            throw new IllegalArgumentException("Cần đủ họ tên, bác sĩ, dịch vụ và thời gian khám.");
        if (doctors.stream().noneMatch(d -> d.id().equals(doctorId))) throw new IllegalArgumentException("Không tìm thấy bác sĩ.");
        if (services.stream().noneMatch(s -> s.id().equals(serviceId))) throw new IllegalArgumentException("Không tìm thấy dịch vụ.");
        boolean busy = appointments.values().stream().anyMatch(a -> a.doctorId().equals(doctorId)
                && a.startAt().equals(startAt) && a.status() == AppointmentStatus.BOOKED);
        if (busy) throw new IllegalArgumentException("Khung giờ này đã có người đặt.");
        Appointment item = new Appointment(appointmentIds.incrementAndGet(), patientName, doctorId, serviceId, startAt, AppointmentStatus.BOOKED);
        appointments.put(item.id(), item);
        return item;
    }

    public synchronized Optional<Appointment> findAppointment(Long id) { return Optional.ofNullable(appointments.get(id)); }

    public synchronized Appointment cancel(Long id) {
        Appointment current = appointments.get(id);
        if (current == null) throw new IllegalArgumentException("Không tìm thấy lịch hẹn.");
        Appointment updated = current.withStatus(AppointmentStatus.CANCELLED);
        appointments.put(id, updated);
        return updated;
    }
}
