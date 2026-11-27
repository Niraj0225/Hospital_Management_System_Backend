package com.hms.Appointment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDetails {
    private Long id;
    private Long patientId;
    private String patientName;
    private String phone;
    private Long doctorId;
    private String doctorName;
    private LocalDateTime appointmentTime;
    private Status status;
    private String reason;
    private String notes;

    public AppointmentDetails(Long id, Long patientId, String patientName, String email, String phone, Long doctorId, String doctorName, LocalDateTime appointmentTime, Status status, String reason, String notes) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.phone = phone;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.reason = reason;
        this.notes = notes;
    }
}
