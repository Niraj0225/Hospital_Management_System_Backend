package com.hms.controller;

import com.hms.dto.DoctorDropdown;
import com.hms.dto.PatientDTO;
import com.hms.exception.HmsException;
import com.hms.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/profile/patient")
@RequiredArgsConstructor
@Validated
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/add")
    public ResponseEntity<Long> addPatient(@RequestBody @Valid PatientDTO patientDTO) throws HmsException {
        return new ResponseEntity<>(patientService.addPatient(patientDTO), HttpStatus.CREATED);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<PatientDTO> getPatientById(@PathVariable Long id) throws HmsException {
        return new ResponseEntity<>(patientService.getPatientById(id), HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<PatientDTO> updatePatient(@RequestBody PatientDTO patientDTO) throws HmsException {
        System.out.println("Patient Controller data "+ patientDTO);
        return new ResponseEntity<>(patientService.updatePatient(patientDTO), HttpStatus.OK);
    }
    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> patientExists(@PathVariable Long id) throws HmsException {
        return new ResponseEntity<>(patientService.patientExists(id), HttpStatus.OK);
    }

    @GetMapping("/getProfileId/{id}")
    public ResponseEntity<Long> getProfileId(@PathVariable Long id) throws HmsException{
        return new ResponseEntity<>(patientService.getPatientById(id).getProfilePictureId(),HttpStatus.OK);
    }

    @GetMapping("/getPatientsById")
    public ResponseEntity<List<DoctorDropdown>> getPatientsById(@RequestParam List<Long> ids) throws HmsException {
        return new ResponseEntity<>(patientService.getPatientsById(ids), HttpStatus.OK);
    }

    @GetMapping("/getAllPatients")
    public ResponseEntity<List<PatientDTO>> getAllPatient() throws HmsException{
        return new ResponseEntity<>(patientService.getAllPatients(), HttpStatus.OK);
    }
}
