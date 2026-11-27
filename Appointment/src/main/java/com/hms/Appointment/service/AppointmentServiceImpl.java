package com.hms.Appointment.service;

import com.hms.Appointment.clients.ProfileClient;
import com.hms.Appointment.dto.*;
import com.hms.Appointment.entity.Appointment;
import com.hms.Appointment.exception.HmsException;
import com.hms.Appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService{

    private final AppointmentRepository appointmentRepository;
    private final ApiService apiService;
    private final ProfileClient profileClient;


    @Override
    public Long scheduleAppointment(AppointmentDTO appointmentDTO) throws HmsException {
        Boolean doctorExist=profileClient.doctorExists(appointmentDTO.getDoctorId());
        if (doctorExist == null || !doctorExist){
            throw new HmsException("Doctor not found");
        }
        Boolean patientExist=profileClient.patientExists(appointmentDTO.getPatientId());
        if (patientExist == null || !patientExist){
            throw new HmsException("Patient not found");
        }
        appointmentDTO.setStatus(Status.SCHEDULED);
        return appointmentRepository.save(appointmentDTO.toEntity()).getId();
    }

    @Override
    public void cancelAppointment(Long appointmentId) throws HmsException {
       Appointment appointment= appointmentRepository.findById(appointmentId).orElseThrow(()->new HmsException("Appointment not found"));
       if (appointment.getStatus().equals(Status.CANCELLED)){
           throw new HmsException("Appoint already cancel");
       }
       appointment.setStatus(Status.CANCELLED);
       appointmentRepository.save(appointment);
    }

    @Override
    public void completeAppointment(Long appointmentId) {

    }

    @Override
    public void rescheduleAppointment(Long appointmentId, String newDateTime) {

    }

    @Override
    public AppointmentDTO getAppointmentDetails(Long appointmentId) throws HmsException {
      return appointmentRepository.findById(appointmentId).orElseThrow(()->new HmsException("Appointment not found")).toDTO();
    }

    @Override
    public AppointmentDetails getAppointmentDetailsWithName(Long appointmentId) throws HmsException {
        AppointmentDTO appointmentDTO=appointmentRepository.findById(appointmentId)
                .orElseThrow(()->new HmsException("Appointment not found")).toDTO();
        DoctorDTO doctorDTO=profileClient.getDoctorById(appointmentDTO.getDoctorId());
        PatientDTO patientDTO=profileClient.getPatientById(appointmentDTO.getPatientId());

        return new AppointmentDetails(appointmentDTO.getId(), appointmentDTO.getPatientId(), patientDTO.getName(),
                patientDTO.getPhone(), appointmentDTO.getDoctorId(),doctorDTO.getName(),appointmentDTO.getAppointmentTime(),
                appointmentDTO.getStatus(), appointmentDTO.getReason(),appointmentDTO.getNotes());
    }

    @Override
    public List<AppointmentDetails> getAllAppointmentByPatientId(Long patientId) throws HmsException {
        return appointmentRepository.findAllByPatientId(patientId).stream()
                .map(appointment ->{
                    DoctorDTO doctorDTO=profileClient.getDoctorById(appointment.getDoctorId());
                    appointment.setDoctorName(doctorDTO.getName());
                    return appointment;
                }).toList();
    }

    @Override
    public List<AppointmentDetails> getAllAppointmentByDoctorId(Long doctorId) throws HmsException {
       List<Appointment> appointments=appointmentRepository.findAllByDoctorId(doctorId);
       return appointments.stream()
               .map(a->{
                   PatientDTO patient =
                           profileClient.getPatientById(a.getPatientId());
                            return new AppointmentDetails(
                                    a.getId(),
                                    a.getPatientId(),
                                    patient.getName(),
                                    patient.getPhone(),
                                    a.getDoctorId(),
                                    null,
                                    a.getAppointmentTime(),
                                    a.getStatus(),
                                    a.getReason(),
                                    a.getNotes()
                            );
                       }).toList();
    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCountByPatient(Long patientId) throws HmsException {
        return appointmentRepository.countCurrentYearVisitsByPatient(patientId);
    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCountByDoctor(Long doctorId) throws HmsException {
        return appointmentRepository.countCurrentYearVisitsByDoctor(doctorId);
    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCounts() throws HmsException {
        return appointmentRepository.countCurrentYearVisits();
    }

    @Override
    public List<ReasonCountDTO> getReasonCountByPatient(Long patientId) {
        return appointmentRepository.countReasonsByPatientId(patientId);
    }

    @Override
    public List<ReasonCountDTO> getReasonCountByDoctor(Long doctorId) {
        return appointmentRepository.countReasonsByDoctorId(doctorId);
    }

    @Override
    public List<ReasonCountDTO> getReasonCount() {
        return appointmentRepository.countReasons();
    }

    @Override
    public List<AppointmentDetails> getTodayAppointment() {
        LocalDate today=LocalDate.now();
        LocalDateTime startOfDay=today.atStartOfDay();
        LocalDateTime endOfDay=today.atTime(LocalTime.MAX);
        return appointmentRepository.findByAppointmentTimeBetween(startOfDay, endOfDay)
                .stream()
                .map(appointment -> {
                    DoctorDTO doctorDTO=profileClient.getDoctorById(appointment.getDoctorId());
                    PatientDTO patientDTO=profileClient.getPatientById(appointment.getPatientId());
                    return new AppointmentDetails(appointment.getId(), appointment.getPatientId(), patientDTO.getName(),
                    patientDTO.getEmail(), patientDTO.getPhone(),appointment.getDoctorId(),
                    doctorDTO.getName(), appointment.getAppointmentTime(),
                    appointment.getStatus(), appointment.getReason(), appointment.getNotes());
                }).toList();
    }
}
