package com.hms.Appointment.repository;

import com.hms.Appointment.entity.ApRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApRecordRepository extends JpaRepository<ApRecord, Long> {

    Optional<ApRecord> findByAppointment_id(Long appointmentId);

    List<ApRecord> findByPatientId(Long patientId);

    Boolean existsByAppointment_Id(Long appointmentId);
}
