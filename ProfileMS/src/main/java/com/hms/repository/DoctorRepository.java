package com.hms.repository;

import com.hms.dto.DoctorDropdown;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor,Long> {
    Optional<Doctor> findByEmail(String email);
    Optional<Doctor> findByLicenseNo(String licenseNo);

    @Query("SELECT d.id AS id, d.name AS name FROM Doctor d")
    List<DoctorDropdown> findAllDoctorDropdown();

    @Query("SELECT d.id AS id, d.name AS name FROM Doctor d WHERE d.id in ?1")
    List<DoctorDropdown> findAllDoctorDropdownByIds(List<Long> ids);
}
