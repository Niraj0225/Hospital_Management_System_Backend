package com.hms.Appointment.service;

import com.hms.Appointment.dto.AppointmentDTO;
import com.hms.Appointment.dto.AppointmentDetails;
import com.hms.Appointment.dto.MonthlyVisitDTO;
import com.hms.Appointment.dto.ReasonCountDTO;
import com.hms.Appointment.exception.HmsException;

import java.util.List;

public interface AppointmentService {

    Long scheduleAppointment(AppointmentDTO appointmentDTO) throws HmsException;
    void cancelAppointment(Long appointmentId) throws HmsException;
    void completeAppointment(Long appointmentId);
    void rescheduleAppointment(Long appointmentId, String newDateTime);
    AppointmentDTO getAppointmentDetails(Long appointmentId) throws HmsException;
    AppointmentDetails getAppointmentDetailsWithName(Long appointmentId) throws HmsException;
    List<AppointmentDetails> getAllAppointmentByPatientId(Long patientId) throws HmsException;
    List<AppointmentDetails> getAllAppointmentByDoctorId(Long doctorId) throws HmsException;
    List<MonthlyVisitDTO> getAppointmentCountByPatient(Long patientId) throws HmsException;
    List<MonthlyVisitDTO> getAppointmentCountByDoctor(Long doctorId) throws HmsException;
    List<MonthlyVisitDTO> getAppointmentCounts() throws HmsException;
    List<ReasonCountDTO> getReasonCountByPatient(Long patientId);
    List<ReasonCountDTO> getReasonCountByDoctor(Long doctorId);
    List<ReasonCountDTO> getReasonCount();
    List<AppointmentDetails> getTodayAppointment();
}
