package com.hms.Appointment.repository;

import com.hms.Appointment.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findAllByPrescription_Id(Long prescriptionId);

    List<Medicine> findAllByPrescription_IdIn(List<Long> prescriptionIds);
}
