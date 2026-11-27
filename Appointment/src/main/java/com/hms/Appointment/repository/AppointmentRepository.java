package com.hms.Appointment.repository;

import com.hms.Appointment.dto.AppointmentDetails;
import com.hms.Appointment.dto.MonthlyVisitDTO;
import com.hms.Appointment.dto.ReasonCountDTO;
import com.hms.Appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
    SELECT new com.hms.Appointment.dto.AppointmentDetails(
        a.id,
        a.patientId,
        null,
        null,
        a.doctorId,
        null,
        a.appointmentTime,
        a.status,
        a.reason,
        a.notes
    )
    FROM Appointment a
    WHERE a.patientId = ?1
""")
    List<AppointmentDetails> findAllByPatientId(Long patientId);


    List<Appointment> findAllByDoctorId(Long doctorId);

    @Query("Select new com.hms.Appointment.dto.MonthlyVisitDTO( CAST(FUNCTION('MONTHNAME', a.appointmentTime) AS String), COUNT(a)) from Appointment a " +
            "WHERE a.patientId = ?1 AND YEAR(a.appointmentTime)=YEAR(CURRENT_DATE) GROUP BY FUNCTION('MONTH', a.appointmentTime), CAST(FUNCTION('MONTHNAME', a.appointmentTime) AS String) " +
            "ORDER BY FUNCTION('MONTH', a.appointmentTime)")
    List<MonthlyVisitDTO> countCurrentYearVisitsByPatient(Long patientId);

    @Query("Select new com.hms.Appointment.dto.MonthlyVisitDTO( CAST(FUNCTION('MONTHNAME', a.appointmentTime) AS String), COUNT(a)) from Appointment a " +
            "WHERE a.doctorId = ?1 AND YEAR(a.appointmentTime)=YEAR(CURRENT_DATE) GROUP BY FUNCTION('MONTH', a.appointmentTime), CAST(FUNCTION('MONTHNAME', a.appointmentTime) AS String) " +
            "ORDER BY FUNCTION('MONTH', a.appointmentTime)")
    List<MonthlyVisitDTO> countCurrentYearVisitsByDoctor(Long doctorId);

    @Query("Select new com.hms.Appointment.dto.MonthlyVisitDTO( CAST(FUNCTION('MONTHNAME', a.appointmentTime) AS String), COUNT(a)) from Appointment a " +
            "WHERE YEAR(a.appointmentTime)=YEAR(CURRENT_DATE) GROUP BY FUNCTION('MONTH', a.appointmentTime), CAST(FUNCTION('MONTHNAME', a.appointmentTime) AS String) " +
            "ORDER BY FUNCTION('MONTH', a.appointmentTime)")
    List<MonthlyVisitDTO> countCurrentYearVisits();

    @Query("SELECT new com.hms.Appointment.dto.ReasonCountDTO(a.reason, COUNT(a)) FROM Appointment a WHERE a.patientId=?1 GROUP BY a.reason")
    List<ReasonCountDTO> countReasonsByPatientId(Long patientId);

    @Query("SELECT new com.hms.Appointment.dto.ReasonCountDTO(a.reason, COUNT(a)) FROM Appointment a WHERE a.doctorId=?1 GROUP BY a.reason")
    List<ReasonCountDTO> countReasonsByDoctorId(Long doctorId);

    @Query("SELECT new com.hms.Appointment.dto.ReasonCountDTO(a.reason, COUNT(a)) FROM Appointment a GROUP BY a.reason")
    List<ReasonCountDTO> countReasons();

    List<Appointment> findByAppointmentTimeBetween(LocalDateTime startOfDay, LocalDateTime endOfDay);
}
