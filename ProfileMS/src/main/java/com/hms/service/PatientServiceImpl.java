package com.hms.service;

import com.hms.dto.DoctorDropdown;
import com.hms.dto.PatientDTO;
import com.hms.entity.Patient;
import com.hms.exception.HmsException;
import com.hms.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService{

    private final PatientRepository patientRepository;

    @Override
    public Long addPatient(PatientDTO patientDTO) throws HmsException {
        if (patientDTO.getEmail() !=null && patientRepository.findByEmail(patientDTO.getEmail()).isPresent()){
            throw new HmsException("Patient Already Exist");
        }
        if (patientDTO.getAadhaarNo()!=null && patientRepository.findByAadhaarNo(patientDTO.getAadhaarNo()).isPresent()){
            throw new HmsException("Patient Already Exist");
        }
        return patientRepository.save(patientDTO.toEntity()).getId();
    }

    @Override
    public PatientDTO getPatientById(Long id) throws HmsException {
        return patientRepository.findById(id).orElseThrow(()->new HmsException("Patient Not Found")).toDTO();
    }

    @Override
    public PatientDTO updatePatient(PatientDTO patientDTO) throws HmsException {
       patientRepository.findById(patientDTO.getId()).orElseThrow(()->new HmsException("Patient Not Found"));
        System.out.println("Patient Service data "+ patientDTO);
        return patientRepository.save(patientDTO.toEntity()).toDTO();
    }

    @Override
    public Boolean patientExists(Long id) throws HmsException {
        return patientRepository.existsById(id);
    }

    @Override
    public List<DoctorDropdown> getPatientsById(List<Long> ids) throws HmsException {
        return patientRepository.findAllPatientDropdownByIds(ids);
    }

    @Override
    public List<PatientDTO> getAllPatients() throws HmsException {
        return ((List<Patient>) patientRepository.findAll()).stream().map(Patient::toDTO).toList();
    }
}
