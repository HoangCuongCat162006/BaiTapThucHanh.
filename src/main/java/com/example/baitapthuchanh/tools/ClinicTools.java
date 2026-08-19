package com.example.baitapthuchanh.tools;

import com.example.baitapthuchanh.domain.*;
import com.example.baitapthuchanh.service.ClinicService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class ClinicTools {
    private final ClinicService clinic;
    public ClinicTools(ClinicService clinic) { this.clinic = clinic; }

    @Tool(description = "Tìm bác sĩ theo tên hoặc chuyên khoa. Dùng khi khách hỏi danh sách, chuyên môn hoặc bác sĩ phù hợp.")
    public Object findDoctors(String specialtyOrName) { return clinic.findDoctors(specialtyOrName); }

    @Tool(description = "Tra cứu toàn bộ dịch vụ nha khoa và giá tiền hiện tại của SmileCare.")
    public Object listServices() { return clinic.listServices(); }

    @Tool(description = "Tra cứu các khung giờ còn trống của một bác sĩ trong ngày. doctorId và date là bắt buộc, date có dạng yyyy-MM-dd.")
    public Object findAvailableSlots(Long doctorId, String date) { return clinic.availableSlots(doctorId, LocalDate.parse(date)); }

    @Tool(description = "Đặt lịch khám mới khi đã có đủ họ tên, doctorId, serviceId và thời gian startAt dạng yyyy-MM-ddTHH:mm.")
    public Object bookAppointment(String patientName, Long doctorId, Long serviceId, String startAt) {
        try { return clinic.book(patientName, doctorId, serviceId, LocalDateTime.parse(startAt)); }
        catch (IllegalArgumentException e) { return "Không thể đặt lịch: " + e.getMessage(); }
    }

    @Tool(description = "Tra cứu một lịch hẹn theo mã appointmentId để khách kiểm tra thông tin đã đặt.")
    public Object getAppointment(Long appointmentId) { return clinic.findAppointment(appointmentId).<Object>map(a -> a).orElse("Không tìm thấy lịch hẹn."); }

    @Tool(description = "Hủy lịch hẹn theo mã appointmentId sau khi khách xác nhận muốn hủy.")
    public Object cancelAppointment(Long appointmentId) {
        try { return clinic.cancel(appointmentId); }
        catch (IllegalArgumentException e) { return "Không thể hủy lịch: " + e.getMessage(); }
    }
}
