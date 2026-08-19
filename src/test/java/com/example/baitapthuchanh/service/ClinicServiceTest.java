package com.example.baitapthuchanh.service;

import com.example.baitapthuchanh.domain.AppointmentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ClinicServiceTest {
    private ClinicService clinic;

    @BeforeEach
    void setUp() { clinic = new ClinicService(); }

    @Test
    void findsDoctorsBySpecialty() { assertEquals(1, clinic.findDoctors("chỉnh nha").size()); }

    @Test
    void returnsServicesAndSlots() {
        assertEquals(3, clinic.listServices().size());
        assertFalse(clinic.availableSlots(1L, LocalDate.of(2026, 9, 10)).isEmpty());
    }

    @Test
    void booksAndPreventsDuplicateSlot() {
        LocalDateTime time = LocalDateTime.of(2026, 9, 10, 9, 0);
        var booked = clinic.book("Nguyễn An", 1L, 1L, time);
        assertEquals(AppointmentStatus.BOOKED, booked.status());
        assertThrows(IllegalArgumentException.class, () -> clinic.book("Trần Bình", 1L, 2L, time));
    }

    @Test
    void cancelsExistingAppointment() {
        var booked = clinic.book("Nguyễn An", 2L, 3L, LocalDateTime.of(2026, 9, 11, 14, 0));
        var cancelled = clinic.cancel(booked.id());
        assertEquals(AppointmentStatus.CANCELLED, cancelled.status());
    }

    @Test
    void rejectsMissingBookingData() {
        assertThrows(IllegalArgumentException.class,
                () -> clinic.book("", 1L, 1L, LocalDateTime.now()));
    }
}
