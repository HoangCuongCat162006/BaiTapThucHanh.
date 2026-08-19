package com.example.baitapthuchanh.tools;

import com.example.baitapthuchanh.service.ClinicService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ClinicToolsTest {
    @Test
    void toolsExposeUsefulBusinessResults() {
        ClinicTools tools = new ClinicTools(new ClinicService());
        assertTrue(tools.findDoctors("nha khoa").toString().contains("Nguyễn"));
        assertTrue(tools.listServices().toString().contains("Lấy cao răng"));
        assertTrue(tools.findAvailableSlots(1L, "2026-09-10").toString().contains("2026-09-10"));
    }
}
