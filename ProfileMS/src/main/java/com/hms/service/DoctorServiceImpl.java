package com.hms.service;

import com.hms.dto.DoctorDTO;
import com.hms.dto.DoctorDropdown;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.exception.HmsException;
import com.hms.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;

    @Override
    public Long addDoctor(DoctorDTO doctorDTO) throws HmsException {
        if (doctorDTO.getEmail() !=null && doctorRepository.findByEmail(doctorDTO.getEmail()).isPresent()){
            throw new HmsException("Doctor Already Exists");
        }
        if (doctorDTO.getLicenseNo()!=null && doctorRepository.findByLicenseNo(doctorDTO.getLicenseNo()).isPresent()){
            throw new HmsException("Doctor Already Exists");
        }
        return doctorRepository.save(doctorDTO.toEntity()).getId();
    }

    @Override
    public DoctorDTO getDoctorById(Long id) throws HmsException {
        return doctorRepository.findById(id).orElseThrow(()->new HmsException("Doctor Not Found")).toDTO();
    }

    @Override
    public DoctorDTO updateDoctor(DoctorDTO doctorDTO) throws HmsException {
        doctorRepository.findById(doctorDTO.getId()).orElseThrow(()->new HmsException("Doctor Not Found"));
        return doctorRepository.save(doctorDTO.toEntity()).toDTO();
    }

    @Override
    public Boolean doctorExists(Long id) {
        return doctorRepository.existsById(id);
    }

    @Override
    public List<DoctorDropdown> getDoctorDropdowns() throws HmsException {
        return doctorRepository.findAllDoctorDropdown();
    }

    @Override
    public List<DoctorDropdown> getDoctorsById(List<Long> ids) throws HmsException {
        return doctorRepository.findAllDoctorDropdownByIds(ids);
    }

    @Override
    public List<DoctorDTO> getAllDoctors() throws HmsException {
        return ((List<Doctor>) doctorRepository.findAll()).stream().map(Doctor::toDTO).toList();
    }

}
