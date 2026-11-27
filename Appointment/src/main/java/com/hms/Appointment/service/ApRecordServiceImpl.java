package com.hms.Appointment.service;

import com.hms.Appointment.clients.ProfileClient;
import com.hms.Appointment.dto.ApRecordDTO;
import com.hms.Appointment.dto.DoctorName;
import com.hms.Appointment.dto.RecordDetails;
import com.hms.Appointment.entity.ApRecord;
import com.hms.Appointment.exception.HmsException;
import com.hms.Appointment.repository.ApRecordRepository;
import com.hms.Appointment.utility.StringListConverter;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ApRecordServiceImpl implements ApRecordService{

    private final ApRecordRepository apRecordRepository;
    private final PrescriptionService prescriptionService;
    private final ProfileClient profileClient;

    @Override
    public Long createApRecord(ApRecordDTO request) throws HmsException {
        Optional<ApRecord> existingRecord=apRecordRepository.findByAppointment_id(request.getAppointmentId());
        if (existingRecord.isPresent()){
            throw new HmsException("Appointment Record Already Exists");
        }
        request.setCreatedAt(LocalDateTime.now());
        Long id= apRecordRepository.save(request.toEntity()).getId();
        if (request.getPrescription() !=null){
            request.getPrescription().setAppointmentId(request.getAppointmentId());
            prescriptionService.savePrescription(request.getPrescription());
        }
        return id;
    }

    @Override
    public void updateApRecord(ApRecordDTO request) throws HmsException {
        ApRecord existing=apRecordRepository.findById(request.getId()).orElseThrow(()->new HmsException("Appointment Record not found"));
        existing.setNotes(request.getNotes());
        existing.setDiagnosis(request.getDiagnosis());
        existing.setFollowUpDate(request.getFollowUpDate());
        existing.setSymptoms(StringListConverter.converterListToString(request.getSymptoms()));
        existing.setTests(StringListConverter.converterListToString(request.getTests()));
        existing.setReferral(request.getReferral());
        apRecordRepository.save(existing);
    }

    @Override
    public ApRecordDTO getApRecordByAppointmentId(Long appointmentId) throws HmsException {
        return apRecordRepository.findByAppointment_id(appointmentId)
                .orElseThrow(()->new HmsException("Appointment Record not found")).toDTO();
    }

    @Override
    public ApRecordDTO getApRecordDetailsByAppointmentId(Long appointmentId) throws HmsException {
        ApRecordDTO record= apRecordRepository.findByAppointment_id(appointmentId)
                .orElseThrow(()->new HmsException("Appointment Record not found")).toDTO();
        record.setPrescription(prescriptionService.getPrescriptionByAppointmentId(appointmentId));
        return record;
    }

    @Override
    public ApRecordDTO getApRecordById(Long recordId) throws HmsException {
        return apRecordRepository.findById(recordId).orElseThrow(()->new HmsException("Appointment Record not found")).toDTO();
    }

    @Override
    public List<RecordDetails> getRecordsByPatientId(Long patientId) throws HmsException {
       List<ApRecord> records=apRecordRepository.findByPatientId(patientId);
       List<RecordDetails> recordDetails=records.stream()
               .map(ApRecord::toRecordDetails)
               .toList();
       List<Long> doctorIds=recordDetails.stream()
               .map(RecordDetails::getDoctorId)
               .distinct()
               .toList();
       List<DoctorName> doctors=profileClient.getDoctorsById(doctorIds);
        Map<Long, String> doctorMap=doctors.stream()
                .collect(Collectors.toMap(DoctorName::getId, DoctorName::getName));
        recordDetails.forEach(record->{
            String doctorName=doctorMap.get(record.getDoctorId());
            if (doctorName !=null){
                record.setDoctorName(doctorName);
            }else {
                record.setDoctorName("Unknown Doctor");
            }
        });
        return recordDetails;

    }

    @Override
    public Boolean isRecordExists(Long appointmentId) throws HmsException {
        return apRecordRepository.existsByAppointment_Id(appointmentId);
    }
}
